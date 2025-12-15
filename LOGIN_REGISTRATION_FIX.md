# Login/Registration Fix Guide

## Problem
Login and registration are showing "Login failed" or "Registration failed" errors.

## Root Cause
The issue is likely related to Room database operations in Java. Room requires certain operations to be called from background threads, and there might be exceptions being thrown that are being caught and re-thrown as generic error messages.

## Solution Applied

### 1. Enhanced Error Logging
Added detailed logging to `UserRepository.java` to see exactly what's failing:
- Logs each step of registration/login
- Prints full stack traces
- Shows specific error messages

### 2. Database Query Executor
Added explicit query executor to `AppDatabase.java` to ensure queries run on background threads.

## How to Debug

### Step 1: Check Logcat
1. Open Android Studio
2. Go to **View → Tool Windows → Logcat**
3. Filter by: `UserRepository` or `AuthViewModel`
4. Look for error messages (red) with stack traces

### Step 2: Test with Demo User
Try logging in with:
- **Username**: `test`
- **Password**: `123456`

This user should be created automatically when the app starts.

### Step 3: Check Database
The app should create a demo user automatically. Check logs for:
```
AppDatabase: ✅ Demo user created successfully
```

## Common Issues and Fixes

### Issue 1: "Cannot access database on the main thread"
**Fix**: Already handled - we're using ExecutorService for all database operations.

### Issue 2: Database not initialized
**Fix**: The database is initialized in `AuthViewModel` constructor. Check logs for:
```
AuthViewModel: Database initialized
```

### Issue 3: User not found
**Possible causes**:
- Database was cleared
- Demo user wasn't created
- Username/password mismatch

**Fix**: Try creating a new account, or check if demo user exists in logs.

### Issue 4: Registration fails silently
**Fix**: Check Logcat for the actual exception. The enhanced logging will show:
- What step failed
- The actual exception message
- Full stack trace

## Next Steps

1. **Run the app** and try to login/register
2. **Check Logcat** immediately after the error
3. **Look for**:
   - `UserRepository: ❌` (errors)
   - `UserRepository: ✅` (success)
   - Stack traces showing the actual exception

4. **Share the Logcat output** so we can see the exact error

## Expected Log Output (Success)

### Successful Registration:
```
UserRepository: registerUser - Checking for existing username: [username]
UserRepository: registerUser - Creating new user
UserRepository: registerUser - Inserting user into database
UserRepository: registerUser - User inserted with ID: [id]
UserRepository: ✅ registerUser - Registration successful
```

### Successful Login:
```
UserRepository: 🔐 loginUser - Searching for username: '[username]'
UserRepository: 🔐 loginUser - User found: [username]
UserRepository: 🔐 loginUser - Verifying password...
UserRepository: ✅ loginUser - Login successful for user: '[username]'
```

## If Still Failing

1. **Clear app data**:
   - Settings → Apps → EasyBudget → Storage → Clear Data
   - This will reset the database

2. **Uninstall and reinstall** the app

3. **Check Logcat** for the actual exception message and share it

The enhanced logging will now show exactly what's failing!

