# Contributing

Thanks for helping with Cache Cleaner.

## Report a bug

Open an issue and include:

- phone model and Android version (and the vendor skin: One UI, HyperOS, ColorOS ...);
- app version (Advanced screen or the release name);
- what you pressed, what you expected, what happened;
- which app's cache was skipped, if the cleaning report names one.

Cleaning depends on each vendor's Settings screens, so reports from devices other than Samsung are especially useful.

## Send a change

1. Fork the repo and branch from `main`.
2. Build with `./gradlew assembleBazaarDebug` (Android Studio with the Android 16 SDK, JDK 17).
3. Keep changes small and in the existing style. Do not rename existing strings, classes or the package.
4. Add every user-visible string to both `values/strings.xml` and `values-fa/strings.xml`.
5. Open a pull request that says what changed and on which device you tried it.

The app must stay free of the internet permission, ads, analytics and accounts.

## Security

Report a vulnerability privately through the repository's Security tab (Report a vulnerability), not in a public issue.

## License

By contributing you agree that your work is released under the [MIT License](LICENSE).
