# Instructions for Building & Testing Agen CCTV

## Prerequisites
1. **Android Studio** (Hedgehog 2023.1.1 or newer recommended)
2. **JDK 17** configured in Android Studio / environment
3. **Google Services File**: Download `google-services.json` from your Firebase Console and place it in `app/src/main/res/raw/google-services.json` or `app/google-services.json`.

## Build Instructions (via Android Studio)
1. Open Android Studio.
2. Select **File > Open** and choose the `CompyProject` directory.
3. Wait for Gradle Sync to complete.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)** to generate the debug APK.
5. The output APK will be located at:
   `app/build/outputs/apk/debug/app-debug.apk`

## Command-Line Build (if Gradle CLI is installed)
```bash
# Generate Gradle Wrapper
gradle wrapper

# Build Debug APK
./gradlew assembleDebug

# Build Release APK
./gradlew assembleRelease
```

## Testing RTSP Stream & Auth
1. **Google Auth:** Configure SHA-1 fingerprint in Firebase Console.
2. **RTSP Stream:** Ensure device and RTSP IP Camera are on the same local network.
3. **Google Drive Sync:** Sign in with Google account to enable auto-uploading of recordings.
