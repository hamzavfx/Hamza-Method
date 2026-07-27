# Hamza Method - Professional Android Video Processing App
**Built with Kotlin, Jetpack Compose Material Design 3, and FFmpeg-Kit Full GPL.**

## How to Open and Build in Android Studio

1. **Unzip** this downloaded folder (`HamzaMethod_AndroidProject.zip`) to your computer.
2. Open **Android Studio** (Koala / Iguana or newer recommended).
3. Click **Open** (or File -> Open) and select the unzipped **`HamzaMethod`** directory (the folder containing `build.gradle.kts` and `settings.gradle.kts`).
4. Wait for Android Studio to sync the Gradle project and download required dependencies:
   - Android Gradle Plugin 8.2+
   - Kotlin 1.9.22+
   - Jetpack Compose M3 BOM
   - `com.arthenica:ffmpeg-kit-full-gpl:6.0-2`
   - androidx.media3 (ExoPlayer)
5. Connect your Android device (Android 10 API 29 up to Android 15 API 35) via USB or Wi-Fi debugging, or start an Android Virtual Device (ARM64 or x86_64).
6. Click the green **Run (Play)** button or select **Build -> Build Bundle(s) / APK(s) -> Build APK(s)** from the menu bar!

## Features Included in This Project
- **One-Click Hamza Method**: Optimized H.264 + AAC encoding preserving original resolution & frame rate.
- **FFmpeg Engine**: Real-time log parser parsing frame counts, encoding speed (e.g., 4x), bitrate, and ETA calculation.
- **Android 10-15 Scoped Storage**: Automatic saving of output videos into your Gallery's **"Hamza Method"** folder inside Movies or Pictures without legacy storage prompts.
- **Material Design 3 Dark Theme**: Deep obsidian black (`#0B0E14`) and electric cyan (`#00D2FF`) accents modeled after professional video suites.
