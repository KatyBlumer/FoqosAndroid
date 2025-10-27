package com.foqos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Profile detail/edit screen
 * Port of iOS BlockedProfileView.swift
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailScreen(
    profileId: String?,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    val isNewProfile = profileId == "new"
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNewProfile) "New Profile" else "Edit Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Profile Name") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Text(
                text = "Select apps to block",
                style = MaterialTheme.typography.titleMedium
            )
            
            // TODO: App selector
            Card {
                Text(
                    text = "Tap to select apps",
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            Text(
                text = "Blocking Strategy",
                style = MaterialTheme.typography.titleMedium
            )
            
            // TODO: Strategy selector
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Manual")
                    Text(
                        text = "Block and unblock manually",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    // TODO: Save profile
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isNewProfile) "Create" else "Update")
            }
        }
    }
}
