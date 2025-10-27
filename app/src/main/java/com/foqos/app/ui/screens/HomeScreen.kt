package com.foqos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foqos.app.data.BlockedProfile
import com.foqos.app.ui.components.ProfileCard
import com.foqos.app.util.NFCScanner
import com.foqos.app.util.StrategyManager

/**
 * Home screen - main interface
 * Port of iOS HomeView.swift
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    strategyManager: StrategyManager,
    nfcScanner: NFCScanner,
    onNavigateToProfiles: () -> Unit,
    onNavigateToProfile: (String) -> Unit
) {
    // Observe state from StrategyManager
    val activeSession by strategyManager.activeSession.collectAsState()
    val elapsedTime by strategyManager.elapsedTime.collectAsState()
    val errorMessage by strategyManager.errorMessage.collectAsState()
    
    // Local state
    var showPermissionDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Foqos") },
                actions = {
                    IconButton(onClick = onNavigateToProfiles) {
                        Icon(Icons.Default.Menu, contentDescription = "Profiles")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToProfile("new") }) {
                Icon(Icons.Default.Add, contentDescription = "New Profile")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Show active session if blocking
            if (activeSession != null) {
                ActiveSessionCard(
                    session = activeSession!!,
                    elapsedTime = elapsedTime,
                    isBreakActive = strategyManager.isBreakActive,
                    isBreakAvailable = strategyManager.isBreakAvailable,
                    onStopClicked = { 
                        // TODO: Implement stop based on strategy
                    },
                    onBreakClicked = { strategyManager.toggleBreak() }
                )
            }
            
            // Error message
            errorMessage?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            
            // Welcome message if no profiles
            Text(
                text = "Welcome to Foqos",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Text(
                text = "Focus, the physical way. Block distracting apps using NFC tags or QR codes.",
                style = MaterialTheme.typography.bodyLarge
            )
            
            // Quick start guide
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Getting Started",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Create a profile")
                    Text("2. Select apps to block")
                    Text("3. Choose your blocking strategy")
                    Text("4. Start focusing!")
                }
            }
        }
    }
    
    // Permission dialog
    if (showPermissionDialog) {
        PermissionDialog(
            onDismiss = { showPermissionDialog = false }
        )
    }
}

@Composable
fun ActiveSessionCard(
    session: com.foqos.app.data.BlockedProfileSession,
    elapsedTime: Long,
    isBreakActive: Boolean,
    isBreakAvailable: Boolean,
    onStopClicked: () -> Unit,
    onBreakClicked: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Session Active",
                style = MaterialTheme.typography.titleLarge
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Elapsed time
            val hours = elapsedTime / 3600
            val minutes = (elapsedTime % 3600) / 60
            val seconds = elapsedTime % 60
            
            Text(
                text = String.format("%02d:%02d:%02d", hours, minutes, seconds),
                style = MaterialTheme.typography.displaySmall
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStopClicked,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Stop Session")
                }
                
                if (isBreakAvailable) {
                    Button(
                        onClick = onBreakClicked,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isBreakActive) "End Break" else "Take Break")
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Permissions Required") },
        text = {
            Text(
                "Foqos needs access to usage stats to block apps. " +
                "This is required for the app to work properly."
            )
        },
        confirmButton = {
            Button(onClick = {
                // TODO: Open settings
                onDismiss()
            }) {
                Text("Open Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
