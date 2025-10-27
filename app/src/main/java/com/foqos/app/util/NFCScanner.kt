package com.foqos.app.util

import android.app.Activity
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import com.foqos.app.strategies.ScanResult

/**
 * NFC Scanner utility
 * Handles NFC tag reading on Android
 */
class NFCScanner(private val activity: Activity) {
    
    private var nfcAdapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)
    private var onScanCallback: ((ScanResult?) -> Unit)? = null
    
    /**
     * Check if device has NFC capability
     */
    fun isNFCAvailable(): Boolean {
        return nfcAdapter != null
    }
    
    /**
     * Check if NFC is enabled
     */
    fun isNFCEnabled(): Boolean {
        return nfcAdapter?.isEnabled == true
    }
    
    /**
     * Start scanning for NFC tag
     * @param profileName Name to show in prompt (not used on Android, but kept for API consistency)
     * @param callback Called when tag is scanned or scan fails
     */
    fun scanTag(profileName: String, callback: (ScanResult?) -> Unit) {
        if (!isNFCAvailable()) {
            callback(null)
            return
        }
        
        if (!isNFCEnabled()) {
            callback(null)
            return
        }
        
        // Store callback to be invoked when tag is detected
        onScanCallback = callback
        
        // Android NFC scanning happens automatically via intent filters in AndroidManifest
        // We just need to wait for onNewIntent() to be called in the activity
    }
    
    /**
     * Handle NFC intent from MainActivity
     * Call this from Activity's onNewIntent()
     */
    fun handleIntent(tag: Tag?) {
        if (tag == null) {
            onScanCallback?.invoke(null)
            onScanCallback = null
            return
        }
        
        val tagId = bytesToHex(tag.id)
        
        // Try to read NDEF message if available
        var url: String? = null
        val ndef = Ndef.get(tag)
        if (ndef != null) {
            try {
                ndef.connect()
                val ndefMessage = ndef.ndefMessage
                if (ndefMessage != null) {
                    url = parseNdefMessage(ndefMessage)
                }
                ndef.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        val result = ScanResult(
            id = tagId,
            url = url
        )
        
        onScanCallback?.invoke(result)
        onScanCallback = null
    }
    
    /**
     * Write URL to NFC tag
     * Note: Writing requires the tag to be present when this is called
     */
    fun writeURL(tag: Tag, url: String): Boolean {
        return try {
            val ndef = Ndef.get(tag) ?: return false
            
            val uriRecord = android.nfc.NdefRecord.createUri(url)
            val message = NdefMessage(arrayOf(uriRecord))
            
            ndef.connect()
            ndef.writeNdefMessage(message)
            ndef.close()
            
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = "0123456789ABCDEF"
        val result = StringBuilder(bytes.size * 2)
        
        for (byte in bytes) {
            val i = byte.toInt()
            result.append(hexChars[i shr 4 and 0x0f])
            result.append(hexChars[i and 0x0f])
        }
        
        return result.toString()
    }
    
    private fun parseNdefMessage(message: NdefMessage): String? {
        for (record in message.records) {
            // Check if it's a URI record
            if (record.tnf == android.nfc.NdefRecord.TNF_WELL_KNOWN &&
                record.type.contentEquals(android.nfc.NdefRecord.RTD_URI)) {
                return record.toUri().toString()
            }
        }
        return null
    }
}
