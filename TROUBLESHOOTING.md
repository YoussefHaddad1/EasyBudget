# Troubleshooting Guide - Running the Java App

## ✅ Build Status
- **Build**: SUCCESSFUL ✅
- **Warnings**: Fixed (Room constructor warnings resolved)
- **APK**: Generated successfully

## If You Can't Run the App in Android Studio

### Step 1: Sync Gradle
1. In Android Studio, click **File → Sync Project with Gradle Files**
2. Wait for sync to complete (check bottom status bar)

### Step 2: Invalidate Caches
1. Click **File → Invalidate Caches / Restart**
2. Select **Invalidate and Restart**
3. Wait for Android Studio to restart

### Step 3: Clean and Rebuild
1. Click **Build → Clean Project**
2. Wait for completion
3. Click **Build → Rebuild Project**

### Step 4: Check Run Configuration
1. Click the **Run** dropdown (top toolbar)
2. Select **Edit Configurations...**
3. Verify:
   - **Module**: `app`
   - **Launch**: `Default Activity`
   - Or select `SplashActivity` manually

### Step 5: Check Device/Emulator
1. Make sure you have:
   - A physical device connected (with USB debugging enabled), OR
   - An Android emulator running
2. Check device appears in Android Studio's device dropdown

### Step 6: Manual Install (Alternative)
If Android Studio still won't run it, install manually:

```bash
# Connect your device or start emulator first
./gradlew installDebug
```

Or use ADB directly:
```bash
adb install app\build\outputs\apk\debug\app-debug.apk
```

## Common Issues

### Issue: "Cannot resolve symbol" errors
**Solution**: 
1. File → Invalidate Caches / Restart
2. File → Sync Project with Gradle Files
3. Build → Rebuild Project

### Issue: "Gradle sync failed"
**Solution**:
1. Check internet connection
2. File → Settings → Build, Execution, Deployment → Gradle
3. Try "Use Gradle from: 'gradle-wrapper.properties' file"
4. Click Apply and sync again

### Issue: "App keeps stopping" (Runtime crash)
**Solution**:
1. Check Logcat for error messages
2. Look for stack traces
3. Common causes:
   - Database migration issues
   - Null pointer exceptions
   - Missing resources

### Issue: "No devices found"
**Solution**:
1. For physical device:
   - Enable USB debugging in Developer Options
   - Allow USB debugging on computer
   - Check USB cable
2. For emulator:
   - Tools → Device Manager
   - Create/Start an AVD (Android Virtual Device)

## Verify the Conversion Worked

### Check 1: No Kotlin Files
```bash
# Should return nothing
Get-ChildItem -Recurse -Filter "*.kt" | Where-Object { $_.FullName -notmatch "build|\.gradle" }
```

### Check 2: Java Files Present
```bash
# Should show many .java files
Get-ChildItem -Recurse -Filter "*.java" | Measure-Object
```

### Check 3: Build Success
```bash
./gradlew assembleDebug
# Should end with "BUILD SUCCESSFUL"
```

## Quick Test Commands

### Build APK
```bash
./gradlew assembleDebug
```

### Install on Device
```bash
./gradlew installDebug
```

### Run Tests
```bash
./gradlew test
```

### Check for Errors
```bash
./gradlew build --stacktrace
```

## Still Having Issues?

1. **Check Logcat**: View → Tool Windows → Logcat
   - Filter by your app package: `com.example.easybudget`
   - Look for red error messages

2. **Check Build Output**: View → Tool Windows → Build
   - Look for any red error messages

3. **Check Gradle Console**: View → Tool Windows → Gradle
   - Look for sync errors

4. **Verify Java Version**:
   - File → Project Structure → SDK Location
   - JDK location should be set (Android Studio usually handles this)

## Success Indicators

✅ Build completes without errors
✅ APK file exists in `app/build/outputs/apk/debug/`
✅ No Kotlin files in source code
✅ App installs on device/emulator
✅ App launches without crashing

If all these are true, your conversion is successful!

