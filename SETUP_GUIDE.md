# Foqos Android - Setup Guide

## Quick Start (5 minutes)

1. **Install Android Studio**
   - Download from https://developer.android.com/studio
   - Install with default settings

2. **Open Project**
   ```bash
   # Extract the FoqosAndroid folder
   # Open Android Studio → File → Open → Select FoqosAndroid folder
   ```

3. **First Build**
   - Android Studio will automatically:
     - Download Gradle
     - Download Android SDK components
     - Sync dependencies
   - Wait for "Gradle sync" to complete (bottom right status bar)
   - Click "Make Project" (hammer icon) to build

4. **Run on Device**
   - Connect Android phone via USB
   - Enable Developer Options and USB Debugging on phone
   - Click "Run" (play icon) in Android Studio
   - Select your device

## Detailed Setup

### 1. Android Studio Setup

**Download & Install:**
```
https://developer.android.com/studio
```

**System Requirements:**
- Windows 10/11, macOS 10.14+, or Linux
- 8 GB RAM minimum (16 GB recommended)
- 8 GB disk space (more for Android SDK)

**First Launch:**
1. Open Android Studio
2. Follow setup wizard
3. Install recommended SDK packages
4. Create/sign in to Google account (optional)

### 2. Project Setup

**Open Project:**
```
File → Open → Navigate to FoqosAndroid → Open
```

**Gradle Sync:**
- Should happen automatically
- If not: File → Sync Project with Gradle Files
- Wait for dependencies to download (~5-10 minutes first time)

**SDK Setup:**
- Android Studio will prompt to install missing SDK components
- Click "Install" for any missing items
- Minimum SDK: API 26 (Android 8.0)
- Target SDK: API 34 (Android 14)

### 3. Running the App

**On Physical Device (Recommended):**

1. **Enable Developer Mode on Phone:**
   - Settings → About Phone
   - Tap "Build Number" 7 times
   - Return to Settings → System → Developer Options

2. **Enable USB Debugging:**
   - Settings → Developer Options
   - Enable "USB Debugging"

3. **Connect via USB:**
   - Plug phone into computer
   - Allow USB debugging when prompted on phone
   - Click "Run" in Android Studio
   - Select your device

**On Emulator:**

1. **Create Virtual Device:**
   - Tools → Device Manager
   - Create Device
   - Select device (e.g., Pixel 6)
   - Select system image (API 34 recommended)
   - Finish

2. **Run:**
   - Click "Run"
   - Select emulator

**Note:** NFC features won't work on emulator. Use physical device for full testing.

### 4. Granting Permissions

The app needs special permissions to function:

**Usage Stats Permission (Required for App Blocking):**
1. Open Foqos app
2. When prompted, go to Settings
3. Or manually:
   - Settings → Apps → Special app access
   - Usage access
   - Find Foqos → Enable

**Camera Permission (For QR Codes):**
- Will be requested when you try to scan QR code
- Just tap "Allow"

**NFC:**
- Automatic if device has NFC
- Make sure NFC is enabled in phone settings

**Notifications:**
- Will be requested on first session
- Tap "Allow" for session reminders

## Project Structure Explained

```
FoqosAndroid/
├── app/                          # Main application module
│   ├── build.gradle.kts          # App dependencies and config
│   ├── src/main/
│   │   ├── AndroidManifest.xml   # App permissions and components
│   │   ├── java/com/foqos/app/
│   │   │   ├── MainActivity.kt   # App entry point
│   │   │   ├── data/             # Database layer
│   │   │   ├── strategies/       # Blocking strategies
│   │   │   ├── util/             # Helper classes
│   │   │   ├── ui/               # User interface (Compose)
│   │   │   └── service/          # Background service
│   │   └── res/                  # Resources (strings, icons, etc.)
│   └── ...
├── build.gradle.kts              # Root project config
├── settings.gradle.kts           # Project modules
└── gradle/                       # Gradle wrapper
```

## Common Issues & Solutions

### Issue: Gradle Sync Failed

**Solution:**
1. File → Invalidate Caches → Invalidate and Restart
2. If still fails: File → Sync Project with Gradle Files
3. Check internet connection (downloads dependencies)

### Issue: SDK Not Found

**Solution:**
1. Tools → SDK Manager
2. Install required SDK versions
3. Android Studio will show which are needed

### Issue: App Won't Run

**Solution:**
1. Check device is connected: `adb devices`
2. Make sure USB debugging enabled
3. Try different USB cable/port
4. Restart Android Studio

### Issue: Kotlin Not Configured

**Solution:**
- Should auto-configure
- If not: Tools → Kotlin → Configure Kotlin in Project

### Issue: Can't Block Apps

**Solution:**
1. Grant Usage Stats permission (see step 4 above)
2. Make sure foreground service is running
3. Check logcat for errors: View → Tool Windows → Logcat

## Building for Release

1. **Generate Signed APK:**
   ```
   Build → Generate Signed Bundle / APK → APK
   ```

2. **Create Keystore:**
   - Build → Generate Signed Bundle
   - Create new keystore
   - Remember password!

3. **Build:**
   - Select release variant
   - Sign with keystore
   - APK will be in `app/release/`

4. **Install on Device:**
   ```bash
   adb install app-release.apk
   ```

## Testing Checklist

- [ ] App launches successfully
- [ ] Can create a profile
- [ ] Can start manual blocking session
- [ ] Apps are blocked during session (need Usage Stats permission)
- [ ] Can stop session
- [ ] NFC tag reading works (on physical device)
- [ ] Can take break during session
- [ ] Session time counts up
- [ ] Deep links work (tap QR code URL)

## Development Tips

**View Logs:**
```
View → Tool Windows → Logcat
```

**Debug:**
- Set breakpoints by clicking line numbers
- Click debug icon (bug) instead of run
- Step through code, inspect variables

**Hot Reload:**
- Compose has instant preview
- Changes to UI code reflect immediately in preview
- Full rebuild needed for non-UI changes

**Database Inspector:**
```
View → Tool Windows → App Inspection → Database Inspector
```
- View Room database tables
- Run queries
- Useful for debugging data issues

## Next Steps

1. **Test Core Functionality:**
   - Create profile
   - Start/stop sessions
   - Test NFC if available

2. **Customize:**
   - Modify colors in `ui/theme/Theme.kt`
   - Add features to strategies
   - Improve UI in `ui/screens/`

3. **Add Features:**
   - Complete QR code scanning
   - Add app selector UI
   - Implement scheduling
   - Build statistics screen

4. **Deploy:**
   - Test on multiple devices
   - Polish UI/UX
   - Generate signed APK
   - Publish to Play Store (optional)

## Resources

**Android Documentation:**
- https://developer.android.com/docs
- https://developer.android.com/jetpack/compose

**Compose Tutorial:**
- https://developer.android.com/jetpack/compose/tutorial

**Room Database:**
- https://developer.android.com/training/data-storage/room

**NFC Guide:**
- https://developer.android.com/guide/topics/connectivity/nfc

**Stack Overflow:**
- https://stackoverflow.com/questions/tagged/android

## Getting Help

1. Check logcat for error messages
2. Google the error message
3. Check Android Studio's built-in help
4. Ask on Stack Overflow with tag [android]

## Troubleshooting

**"Cannot resolve symbol 'R'"**
- File → Sync Project with Gradle Files
- Build → Clean Project → Rebuild Project

**"SDK location not found"**
- File → Project Structure → SDK Location
- Point to Android SDK directory

**"Gradle daemon disappeared unexpectedly"**
- Restart Android Studio
- Restart computer if persists

**App crashes immediately:**
- Check logcat for stack trace
- Verify permissions in AndroidManifest.xml
- Make sure all dependencies are downloaded

---

**You're ready to go!** Open Android Studio, load the project, and start building. 🚀
