# Build iPRO2 Player APK

## Quick Start

### Option 1: Automatic Build Script (Linux/macOS)
```bash
cd iPRO2-AndroidTV
./build-apk.sh
```

### Option 2: Android Studio (All Platforms)
1. Download [Android Studio](https://developer.android.com/studio)
2. File → Open → Select `iPRO2-AndroidTV` folder
3. Build → Make Project
4. Find APK at: `app/build/outputs/apk/debug/app-debug.apk`

### Option 3: Manual Build
```bash
# 1. Install Java 17
sudo apt-get install openjdk-17-jdk  # Ubuntu/Debian

# 2. Run Gradle wrapper
./gradlew assembleDebug

# 3. Get APK
ls app/build/outputs/apk/debug/app-debug.apk
```

## Installation on Android TV

```bash
# Enable developer mode on TV first
adb connect <TV_IP_ADDRESS>
adb install app/build/outputs/apk/debug/app-debug.apk
```

See COMPILER-APK.md for detailed instructions.
