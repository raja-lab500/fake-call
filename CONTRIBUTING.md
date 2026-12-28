# Contributing to Fake Call

Thanks for taking the time to contribute.

## Getting started

1. Fork the repository and clone your fork.
2. Open the project in Android Studio with JDK 17, or use the command line.
3. Check that the debug build works:

   ```bash
   ./gradlew assembleDebug
   ```

## Before you open a pull request

- For a bigger change, open an issue first so we can talk about the approach.
- Keep each pull request focused on one change.
- Follow the official Kotlin code style (the project sets `kotlin.code.style=official`).
- Don't add a permission without explaining why it is needed in the pull request.
- Make sure `./gradlew assembleDebug` still passes.
- Fill in the pull request template.

## Reporting bugs and requesting features

Use the issue templates. Include your Android version and phone model for bugs, and screenshots only if they do not show personal information.

## Code of Conduct

By taking part, you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## License

By contributing, you agree that your contributions are released under the MIT License in [LICENSE](LICENSE).
