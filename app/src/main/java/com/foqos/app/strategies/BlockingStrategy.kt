package com.foqos.app.strategies

import com.foqos.app.data.BlockedProfile
import com.foqos.app.data.BlockedProfileSession

/**
 * Interface for blocking strategies
 * Direct port from iOS BlockingStrategy protocol
 */
interface BlockingStrategy {
    val id: String
    val name: String
    val description: String
    val iconName: String  // Material icon name
    
    /**
     * Start blocking for a profile
     * @return null if successful, error message if failed
     */
    suspend fun startBlocking(
        profile: BlockedProfile,
        forceStart: Boolean = false,
        onSessionCreated: (BlockedProfileSession) -> Unit,
        onError: (String) -> Unit
    ): String?
    
    /**
     * Stop blocking for a session
     * @return null if successful, error message if failed
     */
    suspend fun stopBlocking(
        session: BlockedProfileSession,
        profile: BlockedProfile,
        onSessionEnded: (UUID) -> Unit,
        onError: (String) -> Unit
    ): String?
}

import java.util.UUID

/**
 * Result of NFC/QR scan
 */
data class ScanResult(
    val id: String,
    val url: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
