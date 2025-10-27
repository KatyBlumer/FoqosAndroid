# Foqos Android - Quick Reference Card

## 📂 Project Structure
```
FoqosAndroid/
├── app/src/main/java/com/foqos/app/
│   ├── MainActivity.kt           # App entry point
│   ├── FoqosApplication.kt       # Application class
│   │
│   ├── data/                     # Database layer
│   │   ├── BlockedProfile.kt     # Profile entity
│   │   ├── ProfileDao.kt         # Database queries
│   │   └── FoqosDatabase.kt      # Room database
│   │
│   ├── strategies/               # Blocking strategies
│   │   ├── BlockingStrategy.kt   # Strategy interface
│   │   ├── ManualBlockingStrategy.kt
│   │   └── NFCBlockingStrategy.kt
│   │
│   ├── util/                     # Utility classes
│   │   ├── AppBlocker.kt         # App blocking logic
│   │   ├── NFCScanner.kt         # NFC operations
│   │   └── StrategyManager.kt    # Strategy orchestration
│   │
│   ├── ui/                       # User interface
│   │   ├── screens/              # Full screens
│   │   │   ├── HomeScreen.kt
│   │   │   ├── ProfileListScreen.kt
│   │   │   ├── ProfileDetailScreen.kt
│   │   │   └── AppSelectorScreen.kt  # NEW!
│   │   ├── components/           # Reusable components
│   │   │   └── ProfileCard.kt
│   │   └── theme/
│   │       └── Theme.kt          # Material 3 theme
│   │
│   └── service/
│       └── BlockingService.kt    # Foreground monitoring service
│
├── Documentation/
│   ├── PROJECT_SUMMARY.md        # Start here!
│   ├── GETTING_STARTED.md        # Your roadmap
│   ├── SETUP_GUIDE.md            # Android Studio setup
│   ├── INTEGRATION_GUIDE.md      # App selector integration
│   └── README.md                 # Project overview
```

## 🚀 Quick Commands

### Build & Run
```bash
# In Android Studio
Run → Run 'app' (or press ▶️)

# Command line
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

### View Logs
```bash
# Android Studio
View → Tool Windows → Logcat

# Command line
adb logcat | grep Foqos
```

### Clean Build
```bash
# Android Studio
Build → Clean Project
Build → Rebuild Project

# Command line
./gradlew clean build
```

## 🔑 Key Files to Understand

### Core Logic
1. **StrategyManager.kt** - Orchestrates everything (like iOS StrategyManager.swift)
2. **AppBlocker.kt** - Handles app blocking via UsageStatsManager
3. **BlockingService.kt** - Monitors foreground apps

### UI Entry Points
1. **MainActivity.kt** - Handles NFC intents and deep links
2. **FoqosApp.kt** - Root Compose navigation
3. **HomeScreen.kt** - Main screen with profile carousel

### Data Layer
1. **BlockedProfile.kt** - Profile entity (like iOS BlockedProfiles.swift)
2. **FoqosDatabase.kt** - Room database setup
3. **ProfileDao.kt** - Database queries

## 🎨 UI Development

### Compose Basics
```kotlin
@Composable
fun MyScreen() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Hello")
        Button(onClick = { /* action */ }) {
            Text("Click me")
        }
    }
}
```

### State Management
```kotlin
var name by remember { mutableStateOf("") }
TextField(
    value = name,
    onValueChange = { name = it }
)
```

### Navigation
```kotlin
// In FoqosApp.kt
val navController = rememberNavController()
NavHost(navController, startDestination = "home") {
    composable("home") { HomeScreen() }
    composable("profile/{id}") { ProfileDetailScreen() }
}
```

## 🔧 Common Tasks

### Add a New Dependency
Edit `app/build.gradle.kts`:
```kotlin
dependencies {
    implementation("com.example:library:1.0.0")
}
```
Then sync Gradle: File → Sync Project with Gradle Files

### Add a Permission
Edit `app/src/main/AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.CAMERA" />
```

### Create a New Screen
1. Create file in `ui/screens/NewScreen.kt`
2. Add `@Composable` function
3. Add route to `FoqosApp.kt`
4. Navigate: `navController.navigate("new_screen")`

### Access Database
```kotlin
val database = FoqosDatabase.getDatabase(context)
val profiles = database.profileDao().getAllProfiles()
```

## 🐛 Debugging

### Common Errors

**"Cannot resolve symbol R"**
→ File → Sync Project with Gradle Files

**"No signature of method: build_xxxx.android()"**
→ Wrong Gradle syntax, check build.gradle.kts

**App crashes on launch**
→ Check Logcat for stack trace
→ Verify all permissions in AndroidManifest.xml

**Database migration error**
→ Uninstall app, reinstall
→ Or increment database version number

### Useful Logcat Filters
```
package:com.foqos.app         # All Foqos logs
tag:StrategyManager           # Specific class
level:error                   # Only errors
```

## 📱 Testing on Device

### Enable Developer Mode
1. Settings → About Phone
2. Tap "Build Number" 7 times
3. Settings → System → Developer Options
4. Enable "USB Debugging"

### Grant Special Permissions
```
Settings → Apps → Special app access → Usage access → Foqos → Allow
```

### Install APK Manually
```bash
adb install path/to/app.apk
```

## 🎯 Next Steps Checklist

- [ ] Open project in Android Studio
- [ ] Run on your Pixel device
- [ ] Create a test profile
- [ ] Integrate AppSelectorScreen (see INTEGRATION_GUIDE.md)
- [ ] Test app blocking with real apps
- [ ] Add QR code scanning (ML Kit)
- [ ] Polish UI
- [ ] Generate signed APK
- [ ] (Optional) Publish to Play Store

## 💡 Pro Tips

1. **Use Compose Preview**
   - Add `@Preview` to composables
   - See UI changes without building

2. **Hot Reload**
   - Press Ctrl+F10 for Apply Changes
   - Much faster than full rebuild

3. **Database Inspector**
   - View → Tool Windows → App Inspection
   - See Room database in real-time

4. **Logcat is your friend**
   - Add `Log.d("TAG", "message")` everywhere
   - Filter by tag to see specific logs

5. **Kotlin is concise**
   - No semicolons needed
   - Type inference is strong
   - Null safety built-in

## 📚 Learning Resources

**Official:**
- https://developer.android.com/jetpack/compose/tutorial
- https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app

**Quick References:**
- Kotlin syntax: https://kotlinlang.org/docs/basic-syntax.html
- Compose cheat sheet: https://developer.android.com/jetpack/compose/documentation

**Get Help:**
- Ask me! (I can explain concepts, debug, write code)
- Stack Overflow: [android] [kotlin] [jetpack-compose]
- Android Studio: Help → Find Action (Ctrl+Shift+A)

## 🎊 You're All Set!

1. Extract FoqosAndroid.tar.gz
2. Open in Android Studio
3. Read PROJECT_SUMMARY.md for overview
4. Follow GETTING_STARTED.md for next steps
5. Ask me questions as you go!

**The project is ready. Now make it yours!** 🚀
