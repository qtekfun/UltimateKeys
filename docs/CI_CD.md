# CI/CD

Everything runs in GitHub Actions (`.github/workflows/`).

| Workflow | When | What it does |
|---|---|---|
| `ci.yml` | Pull requests, `master`, weekly | `./gradlew check assembleDebug`, known vulnerabilities in the libraries, analysis of the release APK, secrets in the history |
| `release.yml` | Tag `vX.Y.Z` | Checks, builds, signs in a job of its own, publishes both APKs and sends the `full` bundle to internal testing in Google Play |
| `reproducible.yml` | Weekly, by hand | Builds both release APKs twice, in different directories, and compares them |
| `checksums.yml` | Pull requests of Dependabot | Refreshes `gradle/verification-metadata.xml` |

- `check` includes the unit tests of every module and both flavors, lint, detekt, ktlint, `verifyFullHasNoInternet`, `verifyLiteHasInternet`, `originalityCheck`, coverage and the screenshot tests.
- The instrumented tests (`connectedFullDebugAndroidTest`) need a device or an emulator, which the CI does not have: run them by hand when the engine, the dictation or the input service change.
- Dependabot proposes the updates of libraries, Gradle and the actions of the CI. The vendored AOSP engine (`third_party/aosp-latinime/UPSTREAM_COMMIT`) and whisper.cpp are only updated deliberately.
- Commits and titles of pull requests follow Conventional Commits. `master` is protected and always releasable.
- Versions and releases: [RELEASING.md](../RELEASING.md). F-Droid and reproducible builds: [DISTRIBUTION.md](DISTRIBUTION.md).
