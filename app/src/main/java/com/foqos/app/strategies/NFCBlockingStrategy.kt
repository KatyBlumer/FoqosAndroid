package com.foqos.app.strategies

import com.foqos.app.data.BlockedProfile
import com.foqos.app.data.BlockedProfileSession
import com.foqos.app.util.AppBlocker
import com.foqos.app.util.NFCScanner
import java.util.Date
import java.util.UUID

/**
 * NFC blocking strategy - tap same tag to start/stop
 * Direct port from iOS NFCBlockingStrategy.swift
 */
class NFCBlockingStrategy(
    private val appBlocker: AppBlocker,
    private val nfcScanner: NFCScanner
) : BlockingStrategy {
    
    override val id: String = "NFCBlockingStrategy"
    override val name: String = "NFC Tags"
    override val description: String = "Block and unblock profiles by using the exact same NFC tag"
    override val iconName: String = "nfc"
    
    override suspend fun startBlocking(
        profile: BlockedProfile,
        forceStart: Boolean,
        onSessionCreated: (BlockedProfileSession) -> Unit,
        onError: (String) -> Unit
    ): String? {
        // Request NFC scan
        nfcScanner.scanTag(profile.name) { result ->
            if (result != null) {
                // Activate restrictions
                appBlocker.activateRestrictions(profile)
                
                // Create session with tag ID
                val tagId = result.url ?: result.id
                val session = BlockedProfileSession(
                    profileId = profile.id,
                    tag = tagId,
                    forceStarted = forceStart
                )
                
                onSessionCreated(session)
            } else {
                onError("Failed to scan NFC tag")
            }
        }
        
        return null  // Async operation, errors handled in callback
    }
    
    override suspend fun stopBlocking(
        session: BlockedProfileSession,
        profile: BlockedProfile,
        onSessionEnded: (UUID) -> Unit,
        onError: (String) -> Unit
    ): String? {
        // Request NFC scan
        nfcScanner.scanTag(profile.name) { result ->
            if (result != null) {
                val tagId = result.url ?: result.id
                
                // Check if physical unlock tag is required
                if (profile.physicalUnblockNFCTagId != null) {
                    if (profile.physicalUnblockNFCTagId != tagId) {
                        onError("This NFC tag is not allowed to unblock this profile. Physical unblock setting is on.")
                        return@scanTag
                    }
                } else if (!session.forceStarted && session.tag != tagId) {
                    // Must use original tag if not force started
                    onError("You must scan the original tag to stop focus")
                    return@scanTag
                }
                
                // Valid tag - end session
                appBlocker.deactivateRestrictions()
                onSessionEnded(profile.id)
            } else {
                onError("Failed to scan NFC tag")
            }
        }
        
        return null
    }
}
