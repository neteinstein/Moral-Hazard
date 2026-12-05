# CI/CD

Two workflows:

- `.github/workflows/ci.yml`: validation. Triggers: every pull request, pushes to `main`, manual dispatch.
  Runs for the same ref cancel each other (`concurrency`). Its release build is **unsigned** and only kept
  as a workflow artifact.
- `.github/workflows/release.yml`: releases. Triggers: pushes to `main`, manual dispatch. See **Release**.
- `.github/workflows/deploy-web.yml`: publishes the web app to **GitHub Pages**
  (`https://moral-hazard.pedrovicente.pt/`) on every push to `main` and on manual dispatch. It builds
  `:composeApp:wasmJsBrowserDistribution` and deploys it with `actions/deploy-pages`. Needs no secrets;
  one-time setup: repo **Settings -> Pages -> Source: GitHub Actions**, and **Custom domain:
  `moral-hazard.pedrovicente.pt`** with **Enforce HTTPS**. The DNS side is a Cloudflare CNAME
  `moral-hazard -> neteinstein.github.io`, **DNS only** (not proxied) so GitHub can issue the certificate.
  With an Actions-built site the domain lives in the Pages settings, not in a `CNAME` file. Runs independently of the
  signing secrets, so the site updates even before Android releases are configured.

## Jobs (all run in parallel)

| Job | Runner | Command | Artifacts |
|---|---|---|---|
| Build · Android | ubuntu-latest | `./gradlew :androidApp:assembleDebug :androidApp:assembleRelease` | `android-apks` (APKs + R8 `mapping.txt`) |
| Unit tests (JVM) | ubuntu-latest | `./gradlew testAndroidHostTest` (every `commonTest`) | `test-reports` |
| Lint | ubuntu-latest | `./gradlew ktlintCheck :androidApp:lintDebug` | `lint-reports` |
| Coverage (Kover) | ubuntu-latest | `./gradlew koverXmlReport koverHtmlReport koverLog` | `coverage` (HTML + XML), summary on the run page |
| Build · Web (Wasm) | ubuntu-latest | `./gradlew :composeApp:wasmJsBrowserDistribution` | `web-dist` |
| Build · iOS (simulator), **disabled for now** (commented out in `ci.yml`) | macos-26 | `xcodebuild -scheme iosApp -sdk iphonesimulator CODE_SIGNING_ALLOWED=NO build` (the Xcode Run Script phase compiles the Kotlin framework) | — |

All jobs use JDK 21 (Temurin) and `gradle/actions/setup-gradle` for caching. The release build
exercises R8 (minify + resource shrinking), so obfuscation problems surface on every PR.

Dependabot (`.github/dependabot.yml`) opens weekly PRs for Gradle dependencies and GitHub Actions.
Every version bump still has to pass this pipeline (KMP/Compose compatibility is enforced by actually
compiling all targets).

## Release (`release.yml`)

Modelled on neteinstein/SMS-Redirect's `release.yml`, **without the Google Play upload**. On every push to `main`:

1. Bumps the patch version in `androidApp/build.gradle.kts` (`versionName`) and pushes
   `chore: bump version to X.Y.Z [skip ci]` to `main`. `versionCode` is derived from `versionName`
   (`MMmmmppp00`, e.g. 1.0.12 -> 10001200), so it always increases.
2. Builds the signed release APK + AAB (`:androidApp:assembleRelease :androidApp:bundleRelease`) and the
   web bundle, and checks the APK signature with `apksigner`.
3. Creates GitHub release `vX.Y.Z` with `MoralHazard_vX.Y.Z.apk`, `.aab`, `MoralHazard_web_vX.Y.Z.zip`
   and the R8 `mapping_vX.Y.Z.txt`, plus generated release notes.

Nothing is uploaded to Google Play. To add that later, port SMS-Redirect's Play steps
(`.github/scripts/play_publish.py` + a `PLAY_STORE_SERVICE_ACCOUNT_JSON` secret).

Without `MH_RELEASE_KEYSTORE_BASE64` the run stops after a warning: no version bump, no release.
The workflow pushes to `main`, so branch protection must let `github-actions[bot]` push (as in SMS-Redirect).

## Secrets

| Secret | Used by | Required? | Notes |
|---|---|---|---|
| `GOOGLE_SERVICES_JSON` | all jobs (via `scripts/ci/provide-google-services.sh`) | No | Full contents of the real `google-services.json`. When absent, the committed placeholder `androidApp/google-services.json.ci` is copied in: enough to build, useless for talking to Firebase. |
| `MH_RELEASE_KEYSTORE_BASE64` | `release.yml` | For releases | `base64 -w0 release.jks`. Decoded to a temp file whose path is passed as `MH_RELEASE_KEYSTORE_PATH`. |
| `MH_RELEASE_KEYSTORE_PASSWORD`, `MH_RELEASE_KEY_ALIAS`, `MH_RELEASE_KEY_PASSWORD` | `release.yml` -> `androidApp` release signing | For releases | `androidApp/build.gradle.kts` signs `release` only when `MH_RELEASE_KEYSTORE_PATH` is set (locally: export all four yourself). |
| `GoogleService-Info.plist` | — | Not used yet | iOS has no Firebase yet. If added, follow the same `*.ci` placeholder pattern. |

Real credential files are gitignored (`google-services.json`, `GoogleService-Info.plist`, `*.jks`,
`*.keystore`, `*.p12`, `*.mobileprovision`).

## Signing status per platform

| Platform | Status |
|---|---|
| Android debug | Signed with the auto-generated debug key. |
| Android release | Unsigned in `ci.yml` (validation). **Signed in `release.yml`** and attached to a GitHub release. No Play upload (deliberately). Crashlytics mapping upload is disabled unless `-Pmh.crashlytics.uploadMapping=true`. |
| iOS | **Unsigned** (`CODE_SIGNING_ALLOWED=NO`, simulator SDK). `TEAM_ID` in `iosApp/Configuration/Config.xcconfig` is empty in git. No TestFlight job yet. |
| Web | No signing. Deployed to GitHub Pages on every push to `main`; also a CI artifact and a zip on each GitHub release. Needs a browser with WasmGC (Chrome/Edge 119+, Firefox 120+, Safari 18.2+). |

## Not (yet) covered

- Instrumented Android tests / iOS simulator tests (`iosSimulatorArm64Test`) — commonTest is verified on
  the JVM only.
- Store deployment (Play, TestFlight). Android releases are GitHub releases only; the web app is on GitHub Pages.
