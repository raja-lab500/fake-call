# Fake Call

![Platform](https://img.shields.io/badge/platform-Android-3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)
![minSdk](https://img.shields.io/badge/minSdk-26-blue)
![Version](https://img.shields.io/badge/version-3.0.0-informational)
![License](https://img.shields.io/badge/license-MIT-green)

A fake incoming-call app for Android, built with Kotlin and Jetpack Compose and styled after the Google Phone dialer.

## Table of contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Permissions](#permissions)
- [Build and run](#build-and-run)
- [Download](#download)
- [Limitations](#limitations)
- [Roadmap](#roadmap)
- [Responsible use](#responsible-use)
- [Contributing](#contributing)
- [Changelog](#changelog)
- [License](#license)
- [Disclaimer](#disclaimer)

## Features

- **Scheduled fake calls**: pick a contact and a delay, and the call rings at that time using an exact alarm.
- **Full-screen call screen**: the call shows over the lock screen. Answer with a horizontal swipe or a single tap, depending on your setting.
- **Flip to silence**: turn the phone face down while it rings to silence it. Uses the accelerometer and can be turned off in settings.
- **Caller ID announcement**: an optional text-to-speech line, "Incoming voice call from <name>". Set it to Never, Only when using a headset, or Always.
- **Calling cards**: each fake contact has a name, number, label, backdrop, font, name colour, and an optional photo and audio clip.
- **Simulated voice**: when no audio clip is set, the call can speak a short script with text-to-speech.
- **In-call screen**: Keypad, Mute, Speaker and More buttons, a red End Call button, and a keypad that plays DTMF tones.
- **Proximity screen-off**: the screen turns off when the phone is held to your ear. Can be turned off.
- **Quick Settings tile**: starts a fake call from a chosen contact after a set delay (10 seconds by default).
- **Suspected spam label**: mark a contact as suspected spam to show a red warning on the call screen.
- **Recents, contacts and keypad**: the main screens use a Google Phone style layout.
- **Settings**: call gesture, name sort order (first or last name), four dark colour themes, vibration and dial pad tone toggles, quick decline messages, a blocked-number list, and a calling account label.

## Tech stack

- Kotlin 2.0.21
- Jetpack Compose with the Compose BOM 2024.12.01, Material 3 and Material Icons Extended
- AndroidX Core KTX, Activity Compose and Lifecycle Runtime KTX
- Android Gradle Plugin 8.7.3
- compileSdk and targetSdk 35, minSdk 26
- JDK 17
- Settings and call history are saved on the device as JSON. The app declares no internet permission.

## Project structure

```
app/src/main/java/com/arpit/fakecall/
├── MainActivity.kt              App entry point, navigation drawer and tabs
├── audio/
│   └── FakeCallAudioManager.kt  Ringtone, ringback, caller ID speech and voice playback
├── data/
│   └── FakeCallStore.kt         Settings, contacts and call history saved as JSON
├── model/
│   └── FakeCallModels.kt        Data classes and enums (settings, contacts, call logs)
├── scheduler/
│   ├── FakeCallScheduler.kt     Schedules fake calls with exact alarms
│   └── FakeCallReceiver.kt      Shows the incoming call notification and opens the call screen
├── service/
│   └── FakeCallTileService.kt   Quick Settings tile
├── ui/
│   ├── FakeCallActivity.kt      Incoming and in-call screen
│   ├── components/
│   │   ├── FakeCallDialogs.kt   Dialogs for contacts and calling cards
│   │   └── UriImageLoader.kt    Loads gallery photos for calling cards
│   ├── screens/
│   │   ├── HomeRecentsScreen.kt
│   │   ├── ContactsScreen.kt
│   │   ├── KeypadScreen.kt
│   │   └── SettingsScreen.kt
│   └── theme/
│       └── Theme.kt             Material 3 colour palettes
```

## Permissions

The app asks for these in `app/src/main/AndroidManifest.xml`:

- `VIBRATE`: vibrate the phone while a fake call rings.
- `WAKE_LOCK`: keep the screen on while the call screen is shown.
- `POST_NOTIFICATIONS`: show the incoming call notification (Android 13 and newer).
- `USE_FULL_SCREEN_INTENT`: open the call screen over the lock screen.
- `SCHEDULE_EXACT_ALARM`: ring at the exact time you scheduled.
- `MODIFY_AUDIO_SETTINGS`: change audio routing for the call sound.

There is no internet permission.

## Build and run

> **Current status:** the source in this repository does not compile yet. The build reports 18 errors in three files: `ui/FakeCallActivity.kt` (an unresolved `AddCall` icon reference and an invalid string on one line) and `ui/screens/SettingsScreen.kt` (two text blocks with line breaks inside a string literal). See [Limitations](#limitations). The steps below are the intended build steps once those errors are fixed.

Requirements: Android Studio (or the Android SDK), JDK 17, and an Android 8.0 (API 26) or newer device or emulator.

Android Studio:

1. Open the project folder.
2. Let Gradle sync with JDK 17.
3. Press Run.

Command line:

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

The project has a GitHub Actions workflow, `.github/workflows/build-apk.yml`, that builds the debug APK on pushes to `main` or `master` and uploads it as a workflow artifact.

## Download

No APK is published yet, because the current source does not compile (see [Build and run](#build-and-run)). A debug APK will be added here once the build passes.

## Limitations

- The source does not compile yet. The build fails on a missing `AddCall` icon reference, an invalid string in `ui/FakeCallActivity.kt`, and string literals with line breaks in `ui/screens/SettingsScreen.kt`.
- Not yet tested on a physical device. The project has no automated tests yet.
- Call recording is a visual "REC" label only. No audio is recorded.
- The blocked-number list is saved, but it does not block anything because the app only makes fake calls.
- Fake calls are not part of the phone system, so they never appear in the real call log.
- Flip to silence and proximity screen-off depend on the phone's sensors, which differ between models.
- The caller ID announcement uses US English text-to-speech.
- On newer Android versions you may need to allow exact alarms for the app in system settings for scheduled calls to ring on time.

## Roadmap

- Test on several phones and Android versions.
- Add unit tests for the settings store and the call scheduler.
- Make a signed release build.
- Make the recording label and the blocked-number list match what the app really does, or remove them.

## Responsible use

Fake Call is for harmless fun, such as getting out of a boring meeting or a bad date. Don't use it to deceive or frighten people, to scam anyone, or to impersonate a real company, bank, government office or person. Check the laws where you live before using fake calls or recording labels in ways that could mislead others.

## Contributing

Contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) first, and follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## License

Released under the MIT License. See [LICENSE](LICENSE).

## Disclaimer

Fake Call is an independent project. It is not affiliated with, endorsed by or sponsored by Google LLC. Google, Google Phone and Google Dialer are trademarks of Google LLC.
