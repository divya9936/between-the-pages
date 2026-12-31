# Between the Pages

Between the Pages is a personal, offline-first reading app. Add books to shelves, track reading progress, and make a cozy reading nook. Your library and settings are stored on your phone, and no account is required.

## Features

- Organize books on **To read**, **Currently reading**, **Read**, and **Wishlist** shelves.
- Track reading progress, finished dates, and ratings; reorder books on a shelf.
- View your current read, finished-book count, reading streak, and reading calendar.
- Customize the reading nook and optionally schedule a daily local reminder.
- Share an invite message through Android’s share sheet. Friend shelves and activity syncing are not implemented.
- View a warm wooden bookshelf with spine-out books and occasional face-out covers.

## Requirements

- Android Studio
- Android SDK 35
- JDK 17
- Android phone or emulator running Android 8.0 (API 26) or newer

## Set up and run

1. Clone or download this repository and open its folder in Android Studio. Wait for Gradle sync to finish.
2. Satoshi font files are downloaded locally and are not included in the repository. Review Fontshare’s [Satoshi license](https://www.fontshare.com/fonts/satoshi), then run `scripts\setup-fonts.ps1` in PowerShell from the project folder and accept the license prompt.
3. Connect your phone with USB debugging enabled and approve its debugging prompt. Select the phone in Android Studio and press **Run**.

To install without USB debugging, use **Build → Build APK(s)** in Android Studio. Transfer `app/build/outputs/apk/debug/app-debug.apk` to the phone, open it, and allow installation from that file app if Android asks. This debug APK is intended for testing.

## Credits

- [Satoshi](https://www.fontshare.com/fonts/satoshi), designed by Deni Anggara / Indian Type Foundry and distributed through Fontshare. The font is obtained separately under the ITF Free Font License.
- Built with Kotlin, Jetpack Compose, Material 3, and AndroidX.
