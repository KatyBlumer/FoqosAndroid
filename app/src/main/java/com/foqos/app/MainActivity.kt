package com.foqos.app

import android.content.Intent
import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.foqos.app.data.FoqosDatabase
import com.foqos.app.ui.FoqosApp
import com.foqos.app.ui.theme.FoqosTheme
import com.foqos.app.util.NFCScanner
import com.foqos.app.util.StrategyManager
import java.util.UUID

class MainActivity : ComponentActivity() {
    
    private lateinit var strategyManager: StrategyManager
    private lateinit var nfcScanner: NFCScanner
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize database
        val database = FoqosDatabase.getDatabase(this)
        
        // Initialize strategy manager
        strategyManager = StrategyManager(this, database)
        
        // Initialize NFC scanner
        nfcScanner = NFCScanner(this)
        
        // Handle intent (deep links, NFC tags)
        handleIntent(intent)
        
        setContent {
            FoqosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FoqosApp(
                        strategyManager = strategyManager,
                        nfcScanner = nfcScanner
                    )
                }
            }
        }
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }
    
    private fun handleIntent(intent: Intent?) {
        when (intent?.action) {
            NfcAdapter.ACTION_NDEF_DISCOVERED,
            NfcAdapter.ACTION_TAG_DISCOVERED -> {
                // NFC tag detected
                val tag = intent.getParcelableExtra<android.nfc.Tag>(NfcAdapter.EXTRA_TAG)
                nfcScanner.handleIntent(tag)
            }
            Intent.ACTION_VIEW -> {
                // Deep link (e.g., https://foqos.app/profile/{uuid})
                val data = intent.data
                if (data?.host == "foqos.app" && data.pathSegments.size == 2) {
                    val profileIdString = data.pathSegments[1]
                    try {
                        val profileId = UUID.fromString(profileIdString)
                        strategyManager.toggleSessionFromDeeplink(profileId)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        strategyManager.loadActiveSession()
    }
}
