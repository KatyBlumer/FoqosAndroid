package com.foqos.app.util

import android.app.AppOpsManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.foqos.app.data.BlockedProfile
import com.foqos.app.service.BlockingService
import java.util.Calendar

/**
 * Handles app blocking on Android
 * 
 * IMPORTANT: Android doesn't have iOS's Family Controls API. Instead we use:
 * 1. UsageStatsManager to detect app launches
 * 2. Foreground service to monitor and interrupt blocked apps
 * 3. AccessibilityService (optional, for stricter blocking)
 * 
 * This is less seamless than iOS but achieves similar functionality
 */
class AppBlocker(private val context: Context) {
    
    private val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    
    /**
     * Check if we have PACKAGE_USAGE_STATS permission
     */
    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }
    
    /**
     * Request usage stats permission
     */
    fun requestUsageStatsPermission() {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }
    
    /**
     * Activate app restrictions for a profile
     * Starts the foreground service that monitors and blocks apps
     */
    fun activateRestrictions(profile: BlockedProfile) {
        if (!hasUsageStatsPermission()) {
            // Can't block without permission
            return
        }
        
        // Start foreground service to monitor and block apps
        val intent = Intent(context, BlockingService::class.java).apply {
            putExtra("PROFILE_ID", profile.id.toString())
            putExtra("BLOCKED_APPS", profile.selectedApps.toTypedArray())
            putExtra("ALLOW_MODE", profile.enableAllowMode)
            putExtra("PROFILE_NAME", profile.name)
        }
        
        ContextCompat.startForegroundService(context, intent)
    }
    
    /**
     * Deactivate all restrictions
     * Stops the foreground service
     */
    fun deactivateRestrictions() {
        val intent = Intent(context, BlockingService::class.java)
        context.stopService(intent)
    }
    
    /**
     * Get currently running app package name
     * Used by BlockingService to detect blocked app launches
     */
    fun getCurrentApp(): String? {
        val endTime = System.currentTimeMillis()
        val beginTime = endTime - 1000 * 5 // Last 5 seconds
        
        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_BEST,
            beginTime,
            endTime
        )
        
        if (usageStatsList.isEmpty()) {
            return null
        }
        
        // Get most recently used app
        var recentUsageStats: UsageStats? = null
        for (usageStats in usageStatsList) {
            if (recentUsageStats == null || 
                usageStats.lastTimeUsed > recentUsageStats.lastTimeUsed) {
                recentUsageStats = usageStats
            }
        }
        
        return recentUsageStats?.packageName
    }
    
    /**
     * Check if an app is in the blocked list
     */
    fun isAppBlocked(packageName: String, profile: BlockedProfile): Boolean {
        if (profile.enableAllowMode) {
            // Allow mode: block everything EXCEPT listed apps
            return !profile.selectedApps.contains(packageName)
        } else {
            // Block mode: block only listed apps
            return profile.selectedApps.contains(packageName)
        }
    }
}
