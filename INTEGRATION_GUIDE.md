# Integrating the App Selector

I've created `AppSelectorScreen.kt` for you. Here's how to integrate it:

## Step 1: Update BlockedProfile to Store Selected Apps

In `data/BlockedProfile.kt`, add a field for selected apps:

```kotlin
@Entity(tableName = "blocked_profiles")
data class BlockedProfile(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    val name: String,
    val blockingStrategyId: String = "ManualBlockingStrategy",
    
    // ADD THIS:
    val selectedPackageNames: List<String> = emptyList(),  // Apps to block
    
    val enableLiveActivity: Boolean = false,
    val reminderTimeInSeconds: Int? = null,
    val enableBreaks: Boolean = false,
    val enableStrictMode: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)
```

## Step 2: Add Type Converter for List<String>

Room needs help storing lists. Add to `data/FoqosDatabase.kt`:

```kotlin
class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return value?.joinToString(",") ?: ""
    }
    
    @TypeConverter
    fun toStringList(value: String): List<String> {
        return if (value.isEmpty()) emptyList() else value.split(",")
    }
}

@Database(
    entities = [BlockedProfile::class, BlockedProfileSession::class],
    version = 2,  // Increment version!
    exportSchema = false
)
@TypeConverters(Converters::class)  // Add this
abstract class FoqosDatabase : RoomDatabase() {
    // ... rest of database code
}
```

## Step 3: Add Navigation to App Selector

In `ProfileDetailScreen.kt`, add a button to launch the app selector:

```kotlin
// Add to your ProfileDetailScreen composable:
var showAppSelector by remember { mutableStateOf(false) }
var selectedApps by remember { mutableStateOf(profile?.selectedPackageNames?.toSet() ?: emptySet()) }

// Add this button in your UI:
OutlinedButton(
    onClick = { showAppSelector = true },
    modifier = Modifier.fillMaxWidth()
) {
    Text("Select Apps (${selectedApps.size} selected)")
}

// Add this at the bottom of the screen:
if (showAppSelector) {
    AppSelectorScreen(
        selectedPackageNames = selectedApps,
        onAppsSelected = { apps ->
            selectedApps = apps
            showAppSelector = false
        },
        onBack = { showAppSelector = false }
    )
}
```

## Step 4: Update AppBlocker to Use Selected Apps

In `util/AppBlocker.kt`, modify `activateRestrictions`:

```kotlin
fun activateRestrictions(profile: BlockedProfile) {
    if (!hasUsageStatsPermission()) {
        Log.e("AppBlocker", "No usage stats permission")
        return
    }
    
    // Store the apps to block
    blockedPackageNames = profile.selectedPackageNames.toSet()
    
    // Start the monitoring service
    val intent = Intent(context, BlockingService::class.java).apply {
        putStringArrayListExtra("blocked_apps", ArrayList(blockedPackageNames))
    }
    
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}
```

## Step 5: Test It!

1. Open Android Studio
2. Build the project (it will auto-migrate the database)
3. Create a new profile
4. Tap "Select Apps"
5. Choose some distracting apps (e.g., Instagram, Twitter)
6. Save the profile
7. Start a blocking session
8. Try to open a blocked app → It should be blocked!

## Troubleshooting

**Database migration error?**
- Uninstall the app from your device
- Reinstall (fresh database)

**App not being blocked?**
- Make sure Usage Stats permission is granted
- Check Logcat for BlockingService logs
- Verify BlockingService is running (check notification tray)

**App selector is empty?**
- Check Logcat for errors
- Make sure you've installed some user apps (not just system apps)

## Next Steps

Once this is working, you'll have a fully functional app blocking system! The remaining features (QR codes, scheduling, statistics) are all "nice to haves" - the core functionality will be complete.

Want me to help with any of these steps? Just paste error messages or ask questions!
