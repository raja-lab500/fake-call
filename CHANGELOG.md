# Changelog

All notable changes to this project are documented in this file. The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses [Semantic Versioning](https://semver.org/).

## [3.0.0]

First release of Fake Call, a Material 3 fake incoming-call app styled after the Google Phone dialer.

### Added

- Scheduled fake incoming calls using exact alarms.
- Full-screen call screen that shows over the lock screen. Answer with a horizontal swipe or a single tap.
- Flip to silence, using the accelerometer.
- Caller ID announcement by text-to-speech: Never, Only when using a headset, or Always.
- Calling cards with a backdrop, font, name colour, and optional photo and audio clip.
- Simulated voice script by text-to-speech when no audio clip is set.
- In-call screen with Keypad, Mute, Speaker and More buttons, a red End Call button, and DTMF tones.
- Proximity sensor screen-off during calls.
- Quick Settings tile that starts a fake call from a chosen contact after a delay.
- Suspected spam label on the call screen, a blocked-number list, and quick decline messages in settings.
- Four dark colour themes and a name sort order setting.

### Known issues

- The "REC" label during a call is visual only. No audio is recorded.
- The blocked-number list is saved but does not block any calls.
- The source does not compile yet (unresolved icon reference and invalid string literals in two UI files).
- Not yet tested on a physical device.
