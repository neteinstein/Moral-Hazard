# Moral Hazard: the technical side

Everything about how Moral Hazard is built. The player-facing pitch lives in [README.md](README.md);
the detailed conventions and gotchas for contributors (human or agent) live in [AGENTS.md](AGENTS.md);
the pipeline, secrets and signing live in [CI_CD.md](CI_CD.md).

## Stack

| | |
|---|---|
| Language | **Kotlin 2.4** Multiplatform |
| UI | **Compose Multiplatform 1.12** (Material 3) |
| Targets | Android (minSdk 32, target/compileSdk 37), iOS (`iosArm64`, `iosSimulatorArm64`), Web (`wasmJs`) |
| Build | Gradle 9.8 (Kotlin DSL, version catalog, convention plugins in `build-logic/`), AGP 9.4 |
| Architecture | MVVM (`lifecycle-viewmodel` + `StateFlow`), clean architecture per feature module |
| Navigation | Navigation 3 (`org.jetbrains.androidx.navigation3`) |
| DI | Koin 4.2 |
| Persistence | multiplatform-settings (SharedPreferences / NSUserDefaults / localStorage) |
| Telemetry | Firebase Analytics + Crashlytics (Android only) |
| Quality | `kotlin.test` + `kotlinx-coroutines-test`, Kover, ktlint, Android lint |
| i18n | English + Portuguese, every string a `Localized(en, pt)` value |

## Module layout

```
androidApp/          Android application shell (manifest, MainActivity, Firebase + Koin init, R8 rules)
composeApp/          KMP library: App() root, Navigation 3 host, the one Koin module, iOS + Web entry points
core/i18n/           AppLanguage + Localized (pure Kotlin)
core/audience/       Audience groups + the session's hidden ones (pure Kotlin)
core/designsystem/   Theme, accents, typography, shared components, MhIcons
feature/agegate/     18+ gate + "What is this?" quiz
feature/audience/    "Filter according to your audience?" + group checklist
feature/home/        Game lobby
feature/dilemma/     The Lesser Evil
feature/yesorno/     Yes or No? Why?
feature/ranking/     Rank them!
feature/honest/      Are you really honest?
feature/judge/       You're the judge and jury!
feature/settings/    Theme + language + hidden groups
build-logic/         Convention plugins (moralhazard.kmp.library / compose / feature)
iosApp/              Hand-authored Xcode project
scripts/             CI helpers + offline-check.sh for sandboxed agents
```

Features never depend on each other; only `composeApp` sees all of them. Why it's split this way, and what
goes inside each feature (`domain/`, `data/`, `ui/`), is in [AGENTS.md](AGENTS.md#module-layout).

## Quick start

Local Android builds need a `google-services.json`. Use your real Firebase file, or the CI placeholder:

```bash
cp androidApp/google-services.json.ci androidApp/google-services.json
```

```bash
./gradlew :androidApp:installDebug                      # Android
```

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun       # Web dev server
```

```bash
open iosApp/iosApp.xcodeproj                            # iOS (macOS + Xcode)
```

## Build & verify

```bash
./gradlew testAndroidHostTest                 # all commonTest suites on the JVM
./gradlew ktlintCheck                         # style (ktlintFormat to auto-fix)
./gradlew :androidApp:lintDebug               # Android lint
./gradlew koverHtmlReport                     # coverage -> build/reports/kover/html
./gradlew :androidApp:assembleRelease         # R8-minified release (unsigned unless MH_RELEASE_* env set)
./gradlew :composeApp:wasmJsBrowserDistribution     # Web production bundle
```

No access to Google Maven (sandboxed containers, cloud agents)? `scripts/offline-check.sh` runs ktlint and
the pure-Kotlin tests against a Maven Central mirror. CI on the pull request is the real build signal.

## CI/CD

- `ci.yml`: Android debug + release build, JVM tests, ktlint + Android lint, Kover coverage, Web bundle.
- `deploy-web.yml`: publishes the Web build to GitHub Pages at <https://moral-hazard.pedrovicente.pt> on every push to `main`.
- `release.yml`: bumps the version, builds signed APK + AAB + web zip, and creates a GitHub release.

Details, secrets and signing status: [CI_CD.md](CI_CD.md).

## README media

- **Screenshots** (`docs/screenshots/`) are captured from the live Web build with headless Chromium +
  Playwright at a 412x892 phone viewport, `deviceScaleFactor: 2`, dark colour scheme (the lobby is also
  captured in light). Card content is dealt at random, so a re-capture shows different cards.
- **Demo video** (`docs/brag/`) was made with [/brag](https://github.com/latent-spaces/brag) (the
  `brag-slim` flow): `brag-plan.md` is the storyboard, `brag.mp4` the 21-second 1080p video with sound,
  `brag.jpg` the poster, `brag.gif` the 800px, 15 fps loop that autoplays in the README (GitHub does not
  autoplay video files from the repo), and `share-copy.txt` a ready-to-post caption. To make a new one,
  install the skill and run `/brag` from the repo root:

  ```bash
  npx skills add https://github.com/latent-spaces/brag --skill brag
  ```
