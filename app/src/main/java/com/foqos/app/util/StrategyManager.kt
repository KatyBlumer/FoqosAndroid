package com.foqos.app.util

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foqos.app.data.*
import com.foqos.app.strategies.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID

/**
 * Strategy Manager - orchestrates blocking strategies
 * Direct port from iOS StrategyManager.swift
 */
class StrategyManager(
    private val context: Context,
    private val database: FoqosDatabase
) : ViewModel() {
    
    private val profileDao = database.profileDao()
    private val sessionDao = database.sessionDao()
    
    private val appBlocker = AppBlocker(context)
    private val nfcScanner: NFCScanner? = null  // Will be set from MainActivity
    
    // Observable state
    private val _activeSession = MutableStateFlow<BlockedProfileSession?>(null)
    val activeSession: StateFlow<BlockedProfileSession?> = _activeSession.asStateFlow()
    
    private val _elapsedTime = MutableStateFlow(0L)
    val elapsedTime: StateFlow<Long> = _elapsedTime.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    private val _emergencyUnblocksRemaining = MutableStateFlow(3)
    val emergencyUnblocksRemaining: StateFlow<Int> = _emergencyUnblocksRemaining.asStateFlow()
    
    val isBlocking: Boolean
        get() = _activeSession.value?.isActive == true
    
    val isBreakActive: Boolean
        get() = _activeSession.value?.isBreakActive == true
    
    val isBreakAvailable: Boolean
        get() = _activeSession.value?.isBreakAvailable == true
    
    // Available strategies
    private val strategies: Map<String, BlockingStrategy> by lazy {
        mapOf(
            "ManualBlockingStrategy" to ManualBlockingStrategy(appBlocker),
            "NFCBlockingStrategy" to NFCBlockingStrategy(appBlocker, nfcScanner!!),
            // Add other strategies as needed
        )
    }
    
    init {
        // Start timer for active sessions
        viewModelScope.launch {
            while (true) {
                val session = _activeSession.value
                if (session != null && session.isActive && !session.isBreakActive) {
                    val elapsed = System.currentTimeMillis() - session.startTime.time
                    _elapsedTime.value = elapsed / 1000  // seconds
                }
                kotlinx.coroutines.delay(1000)
            }
        }
    }
    
    /**
     * Load active session from database
     */
    fun loadActiveSession() {
        viewModelScope.launch {
            val session = sessionDao.getActiveSession()
            _activeSession.value = session
        }
    }
    
    /**
     * Toggle blocking for a profile
     */
    fun toggleBlocking(profile: BlockedProfile) {
        viewModelScope.launch {
            if (isBlocking) {
                stopBlocking()
            } else {
                startBlocking(profile)
            }
        }
    }
    
    /**
     * Start blocking with the appropriate strategy
     */
    private suspend fun startBlocking(profile: BlockedProfile) {
        val strategyId = profile.blockingStrategyId
        val strategy = strategies[strategyId] ?: strategies["ManualBlockingStrategy"]!!
        
        strategy.startBlocking(
            profile = profile,
            forceStart = false,
            onSessionCreated = { session ->
                viewModelScope.launch {
                    sessionDao.insertSession(session)
                    _activeSession.value = session
                    _errorMessage.value = null
                }
            },
            onError = { error ->
                _errorMessage.value = error
            }
        )
    }
    
    /**
     * Stop current blocking session
     */
    private suspend fun stopBlocking() {
        val session = _activeSession.value ?: return
        val profile = profileDao.getProfileById(session.profileId) ?: return
        
        val strategyId = profile.blockingStrategyId
        val strategy = strategies[strategyId] ?: strategies["ManualBlockingStrategy"]!!
        
        strategy.stopBlocking(
            session = session,
            profile = profile,
            onSessionEnded = { profileId ->
                viewModelScope.launch {
                    val endedSession = session.copy(endTime = Date())
                    sessionDao.updateSession(endedSession)
                    _activeSession.value = null
                    _elapsedTime.value = 0
                }
            },
            onError = { error ->
                _errorMessage.value = error
            }
        )
    }
    
    /**
     * Toggle break mode
     */
    fun toggleBreak() {
        viewModelScope.launch {
            val session = _activeSession.value ?: return@launch
            val profile = profileDao.getProfileById(session.profileId) ?: return@launch
            
            if (!profile.enableBreaks) return@launch
            
            if (session.isBreakActive) {
                // End break
                val updatedSession = session.copy(breakEndTime = Date())
                sessionDao.updateSession(updatedSession)
                _activeSession.value = updatedSession
                
                // Re-enable restrictions
                appBlocker.activateRestrictions(profile)
            } else if (session.isBreakAvailable) {
                // Start break
                val updatedSession = session.copy(breakStartTime = Date())
                sessionDao.updateSession(updatedSession)
                _activeSession.value = updatedSession
                
                // Temporarily disable restrictions
                appBlocker.deactivateRestrictions()
            }
        }
    }
    
    /**
     * Emergency unblock - bypasses all restrictions
     */
    fun emergencyUnblock() {
        viewModelScope.launch {
            if (_emergencyUnblocksRemaining.value <= 0) return@launch
            
            val session = _activeSession.value ?: return@launch
            
            // Force stop using manual strategy
            val manualStrategy = strategies["ManualBlockingStrategy"]!!
            val profile = profileDao.getProfileById(session.profileId) ?: return@launch
            
            manualStrategy.stopBlocking(
                session = session,
                profile = profile,
                onSessionEnded = {
                    viewModelScope.launch {
                        val endedSession = session.copy(endTime = Date())
                        sessionDao.updateSession(endedSession)
                        _activeSession.value = null
                        _elapsedTime.value = 0
                        
                        // Decrement emergency unblocks
                        _emergencyUnblocksRemaining.value -= 1
                    }
                },
                onError = {}
            )
        }
    }
    
    /**
     * Handle deep link toggle (from QR code or NFC tag URL)
     */
    fun toggleSessionFromDeeplink(profileId: UUID) {
        viewModelScope.launch {
            val profile = profileDao.getProfileById(profileId) ?: run {
                _errorMessage.value = "Profile not found"
                return@launch
            }
            
            val currentSession = sessionDao.getActiveSession()
            
            if (currentSession != null) {
                // Stop current session if same profile
                if (currentSession.profileId == profileId) {
                    if (profile.disableBackgroundStops) {
                        _errorMessage.value = "Background stops disabled for this profile"
                        return@launch
                    }
                    
                    val manualStrategy = strategies["ManualBlockingStrategy"]!!
                    manualStrategy.stopBlocking(
                        session = currentSession,
                        profile = profile,
                        onSessionEnded = {
                            viewModelScope.launch {
                                val endedSession = currentSession.copy(endTime = Date())
                                sessionDao.updateSession(endedSession)
                                _activeSession.value = null
                            }
                        },
                        onError = { _errorMessage.value = it }
                    )
                }
            } else {
                // Start new session
                val manualStrategy = strategies["ManualBlockingStrategy"]!!
                manualStrategy.startBlocking(
                    profile = profile,
                    forceStart = true,
                    onSessionCreated = { session ->
                        viewModelScope.launch {
                            sessionDao.insertSession(session)
                            _activeSession.value = session
                        }
                    },
                    onError = { _errorMessage.value = it }
                )
            }
        }
    }
}
