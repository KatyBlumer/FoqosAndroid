package com.foqos.app.strategies

import com.foqos.app.data.BlockedProfile
import com.foqos.app.data.BlockedProfileSession
import com.foqos.app.util.AppBlocker
import java.util.Date
import java.util.UUID

/**
 * Manual blocking strategy - start/stop from within app
 * Direct port from iOS ManualBlockingStrategy.swift
 */
class ManualBlockingStrategy(
    private val appBlocker: AppBlocker
) : BlockingStrategy {
    
    override val id: String = "ManualBlockingStrategy"
    override val name: String = "Manual"
    override val description: String = "Block and unblock profiles manually through the app"
    override val iconName: String = "touch_app"  // Material icon
    
    override suspend fun startBlocking(
        profile: BlockedProfile,
        forceStart: Boolean,
        onSessionCreated: (BlockedProfileSession) -> Unit,
        onError: (String) -> Unit
    ): String? {
        // Activate app restrictions
        appBlocker.activateRestrictions(profile)
        
        // Create session
        val session = BlockedProfileSession(
            profileId = profile.id,
            tag = id,
            forceStarted = forceStart
        )
        
        onSessionCreated(session)
        return null
    }
    
    override suspend fun stopBlocking(
        session: BlockedProfileSession,
        profile: BlockedProfile,
        onSessionEnded: (UUID) -> Unit,
        onError: (String) -> Unit
    ): String? {
        // End session
        val endedSession = session.copy(endTime = Date())
        
        // Deactivate restrictions
        appBlocker.deactivateRestrictions()
        
        onSessionEnded(profile.id)
        return null
    }
}
