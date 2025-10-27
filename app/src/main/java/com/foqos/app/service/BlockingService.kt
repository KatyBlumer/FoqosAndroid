package com.foqos.app.service

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.foqos.app.MainActivity
import com.foqos.app.R
import com.foqos.app.data.BlockedProfile
import com.foqos.app.util.AppBlocker
import kotlinx.coroutines.*
import java.util.UUID

/**
 * Foreground service that monitors app usage and blocks restricted apps
 * 
 * This is the Android equivalent of iOS's DeviceActivityMonitor extension.
 * It runs continuously while a blocking session is active and:
 * 1. Monitors which app is currently in foreground
 * 2. If blocked app detected, brings our app to foreground with a blocking screen
 */
class BlockingService : Service() {
    
    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private lateinit var appBlocker: AppBlocker
    
    private var profileId: UUID? = null
    private var blockedApps: List<String> = emptyList()
    private var allowMode: Boolean = false
    private var profileName: String = "Focus Session"
    
    override fun onCreate() {
        super.onCreate()
        appBlocker = AppBlocker(this)
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Extract profile info from intent
        intent?.let {
            profileId = UUID.fromString(it.getStringExtra("PROFILE_ID"))
            blockedApps = it.getStringArrayExtra("BLOCKED_APPS")?.toList() ?: emptyList()
            allowMode = it.getBooleanExtra("ALLOW_MODE", false)
            profileName = it.getStringExtra("PROFILE_NAME") ?: "Focus Session"
        }
        
        // Start as foreground service
        val notification = createNotification()
        startForeground(NOTIFICATION_ID, notification)
        
        // Start monitoring apps
        startMonitoring()
        
        return START_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    private fun startMonitoring() {
        serviceScope.launch {
            while (isActive) {
                try {
                    val currentApp = appBlocker.getCurrentApp()
                    
                    if (currentApp != null && currentApp != packageName) {
                        // Check if current app should be blocked
                        val shouldBlock = if (allowMode) {
                            // Allow mode: block everything except allowed apps
                            !blockedApps.contains(currentApp)
                        } else {
                            // Block mode: block only listed apps
                            blockedApps.contains(currentApp)
                        }
                        
                        if (shouldBlock) {
                            // Blocked app detected - show blocking screen
                            showBlockingScreen(currentApp)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                
                // Check every second
                delay(1000)
            }
        }
    }
    
    private fun showBlockingScreen(blockedPackage: String) {
        // Bring our app to foreground with blocking screen
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("SHOW_BLOCKING_SCREEN", true)
            putExtra("BLOCKED_PACKAGE", blockedPackage)
            putExtra("PROFILE_NAME", profileName)
        }
        startActivity(intent)
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Focus Sessions",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows when a focus session is active"
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("$profileName active")
            .setContentText("Tap to view session")
            .setSmallIcon(R.drawable.ic_notification)  // You'll need to add this icon
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
    
    companion object {
        private const val CHANNEL_ID = "foqos_blocking_channel"
        private const val NOTIFICATION_ID = 1
    }
}
