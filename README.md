# Between the Pages

A personal Android bookshelf for organizing books and keeping track of reading. The app is built with Kotlin, Jetpack Compose, and Material 3. Your library and preferences are stored on your phone; no account is required.

## What’s included

- **Bookshelf:** Add books, choose a shelf (To read, Currently reading, Read, or Wishlist), update progress and ratings, and reorder titles.
- **Reading home:** See your current book, progress, finished-book count, and reading streak.
- **Reading calendar:** Browse the dates you finished books.
- **Reading nook:** Personalize shelf decor, wall color, lighting, and reminders.
- **Optional reminders:** Schedule a local daily reading reminder.
- **Friends:** Share an invite message through Android’s share sheet. Friend shelves and activity syncing are not implemented.
- **Warm wooden bookshelf UI** with spine-out books and occasional face-out covers.

## Run on an Android phone

### Requirements

- Android Studio (current stable release)
- Android SDK 35 (install it from **Tools → SDK Manager**)
- JDK 17 (Android Studio’s bundled JDK works)
- A phone running Android 8.0 / API 26 or newer, or an Android emulator

### 1. Get the project

Clone or download this repository, then open the project folder (the folder containing `settings.gradle.kts`) in Android Studio. Let Gradle sync finish.

### 2. Install the Satoshi font files

Satoshi is distributed by Indian Type Foundry through Fontshare under the ITF Free Font License. The font binaries are intentionally not stored in this repository. Read and accept the [Fontshare license terms](https://www.fontshare.com/fonts/satoshi) before installing them. From the project folder, run this once in PowerShell:

```powershell
.\scripts\setup-fonts.ps1
```

This downloads the Regular, Medium, and Bold font files directly from Fontshare into the ignored Android font resources folder. No font files are uploaded to this repository.

### 3. Install and launch

**Android Studio (recommended):** On your phone, enable Developer options and USB debugging, connect it to your computer, approve the debugging prompt, select the device in Android Studio, and press **Run ▶**.

**Build an APK to install manually:** In Android Studio, choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**. After the build completes, copy `app/build/outputs/apk/debug/app-debug.apk` to your phone and open it. If Android asks, allow your file manager to install unknown apps, then confirm the installation. The debug APK is for personal testing, not Play Store distribution.

**Command line (with Android SDK configured):** On Windows PowerShell, run `.\gradlew.bat :app:installDebug` from the project folder while the phone is connected with USB debugging enabled. On macOS/Linux, run `./gradlew :app:installDebug`.

## Build configuration

The project targets Android SDK 35, supports Android 8.0 (API 26) and newer, and uses JDK 17 with the Gradle wrapper. The wrapper downloads Gradle 8.9, which matches the Android Gradle Plugin version configured by this project.

## Privacy

The app has no sign-in, cloud library, analytics, or account requirement. Book details, reading progress, ratings, preferences, and the invite code are saved in app-private storage on the phone; Android backup is disabled. Internet access is used to retrieve book-cover images when a cover URL or ISBN is available. If you choose to share an invite, Android opens the share sheet with a message you can send. Reading reminders are scheduled locally and Android 13+ asks for notification permission.

## Repository contents

This repository contains the Android app source, Gradle build files and wrapper, and these run instructions. Android Studio state, local SDK paths, build outputs, signing keys, and downloaded Satoshi font binaries are excluded.
