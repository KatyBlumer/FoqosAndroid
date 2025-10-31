# GRADLE VERSION FIX

## The Problem
You're getting: "Minimum supported Gradle version is 8.2. Current version is 7.4"

## Quick Fix - Option 1: Let Android Studio Handle It (EASIEST)

1. **When Android Studio shows the Gradle sync error:**
   - Look for a link/button that says "Upgrade Gradle version" or "Use Gradle 8.2"
   - Click it
   - Let Android Studio download and configure the correct version
   - Sync again

This is the easiest approach - Android Studio can auto-fix this!

## Quick Fix - Option 2: Manual Edit (30 seconds)

1. **In your project, open this file:**
   ```
   FoqosAndroid/gradle/wrapper/gradle-wrapper.properties
   ```

2. **Find this line:**
   ```
   distributionUrl=https\://services.gradle.org/distributions/gradle-7.4-bin.zip
   ```

3. **Change it to:**
   ```
   distributionUrl=https\://services.gradle.org/distributions/gradle-8.4-bin.zip
   ```

4. **In Android Studio:**
   - File → Sync Project with Gradle Files
   - Wait for it to download Gradle 8.4 (~2 minutes)

## Quick Fix - Option 3: Command Line (Mac/Linux)

```bash
cd /Users/katyblumer/repos/FoqosAndroid

# Edit the gradle wrapper properties
echo "distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.4-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists" > gradle/wrapper/gradle-wrapper.properties

# Sync in Android Studio
```

## If gradle/wrapper/gradle-wrapper.properties Doesn't Exist

Create the file with this content:

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.4-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

## After the Fix

1. **Sync Gradle:**
   - File → Sync Project with Gradle Files
   - OR click the "Sync Now" banner at the top

2. **Wait for download:**
   - First time will take ~2 minutes to download Gradle
   - You'll see progress in the Build window

3. **Success:**
   - You should see "BUILD SUCCESSFUL" or "Gradle sync finished"
   - Project should now build!

## Still Having Issues?

### Issue: "gradle-wrapper.properties not found"
**Solution:** The file might be missing. Create the directory and file:
```bash
mkdir -p gradle/wrapper
# Then create the file with content above
```

### Issue: "Permission denied"
**Solution:** Make gradlew executable:
```bash
chmod +x gradlew
```

### Issue: Different Gradle version mentioned
**Solution:** As long as it's 8.2 or higher, you're fine. The project specifies 8.2 minimum, but 8.4 is better.

### Issue: Still fails after changing version
**Solution:** 
1. File → Invalidate Caches → Invalidate and Restart
2. Delete `.gradle` folder in project root
3. Try sync again

## Why This Happens

The project was configured for Gradle 8.2+, but your system had Gradle 7.4 cached. This is a common issue when:
- Opening an older project
- Using a different Gradle version than the project expects
- First time opening an Android project

Android Studio makes it easy to fix - just let it auto-update when it offers!

## Next Steps

After Gradle syncs successfully:
1. You should see the project structure appear in Android Studio
2. Try Build → Make Project to compile
3. Connect your device and Run!

---

**TL;DR:** Change `gradle-8.4-bin.zip` in `gradle/wrapper/gradle-wrapper.properties`, then sync in Android Studio.
