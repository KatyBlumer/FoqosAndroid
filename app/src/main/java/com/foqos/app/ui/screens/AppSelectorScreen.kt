package com.foqos.app.ui.screens

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * App Selector Screen - Lets users choose which apps to block
 * Equivalent to iOS FamilyActivityPicker
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSelectorScreen(
    selectedPackageNames: Set<String>,
    onAppsSelected: (Set<String>) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // State for installed apps
    var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    // State for selected apps
    var selectedApps by remember { mutableStateOf(selectedPackageNames) }
    
    // Load installed apps
    LaunchedEffect(Unit) {
        scope.launch {
            installedApps = withContext(Dispatchers.IO) {
                getInstalledApps(context)
            }
            isLoading = false
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Apps to Block") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onAppsSelected(selectedApps) }
                    ) {
                        Text("Done")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Summary of selected apps
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Text(
                                text = "${selectedApps.size} apps selected",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                    
                    // List of apps
                    items(installedApps) { app ->
                        AppListItem(
                            appInfo = app,
                            isSelected = selectedApps.contains(app.packageName),
                            onToggle = {
                                selectedApps = if (selectedApps.contains(app.packageName)) {
                                    selectedApps - app.packageName
                                } else {
                                    selectedApps + app.packageName
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppListItem(
    appInfo: AppInfo,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App icon
        if (appInfo.icon != null) {
            val bitmap = appInfo.icon.toBitmap()
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = appInfo.name,
                modifier = Modifier.size(40.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .padding(8.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        // App name and package
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = appInfo.name,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = appInfo.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Checkbox
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
    
    Divider()
}

/**
 * Get list of user-installed apps (excluding system apps)
 */
private fun getInstalledApps(context: android.content.Context): List<AppInfo> {
    val packageManager = context.packageManager
    
    return packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        .filter { appInfo ->
            // Filter out system apps
            (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0
        }
        .map { appInfo ->
            AppInfo(
                name = appInfo.loadLabel(packageManager).toString(),
                packageName = appInfo.packageName,
                icon = try {
                    appInfo.loadIcon(packageManager)
                } catch (e: Exception) {
                    null
                }
            )
        }
        .sortedBy { it.name.lowercase() }
}

data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable?
)
