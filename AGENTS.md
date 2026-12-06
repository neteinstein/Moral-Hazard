# AGENTS.md — Moral Hazard

Guidance for humans and coding agents working in this repo. Read it all before your first change;
the **Gotchas** section exists because each item has bitten someone.

Moral Hazard is a home for small **dark-humour games** for Android, iOS and Web, built from one
Kotlin Multiplatform codebase. Today it ships five games, each in its own feature module:

| Game | Module | What it is |
|---|---|---|
| The Lesser Evil | `:feature:dilemma` | 135 dilemmas with no good answer from the author's packs: 50 "equally qualified" hiring dilemmas that surface prejudice, 49 moral dilemmas and 36 "taboo" questions. Pick decks and round length, choose (or refuse), get a reflection question, and end with a portrait: how often you picked the "norm", which values you put first, how often you dodged. |
| Yes or No? Why? | `:feature:yesorno` | 68 "very incorrect" question cards (#61-#128). Answer with the card's buttons (Yes/No or the alternatives it names) or out loud for open questions, or pass; then justify yourself. Verdict by how often you passed. |
| Rank them! | `:feature:ranking` | 16 cards (#179-#194) of six things to put in order. Drag rows (handle or long-press) or use the arrows, lock in, defend it. Verdict by how much of the dealt order you changed. |
| Are you really honest? | `:feature:honest` | 38 confessions (#195-#232) made out loud; the room stamps each Believed or Doubted, or you plead the fifth. Verdict by credibility. |
| You're the judge and jury! | `:feature:judge` | 40 cases (#233-#272), each with two huge ruling buttons in blue and yellow (never green/red: neither ruling is the good one). Recusing is allowed. Verdict by how often you recused. |

Plus `:feature:agegate` (the 18+ warning shown until an adult confirms: whoever says they're 18+ must then name
one of five old objects (floppy disk, cassette, Walkman, rotary phone, VHS tape) drawn on screen; minors get a
dilemma whose "let me in" answers dodge forever), `:feature:audience` (asked at every start: "Do you want to filter
according to your audience?"; the groups ticked there are hidden from every game for the session),
`:feature:home` (game lobby) and `:feature:settings` (light/dark/system theme and System/English/Português
language, both persisted, plus the hidden groups, to change or show all). Everything is in English and Portuguese
(see **i18n**).

## Stack

- **Kotlin 2.4** Multiplatform + **Compose Multiplatform 1.12** (Material 3), targets: Android,
  `iosArm64` + `iosSimulatorArm64`, `wasmJs` (browser).
- **AGP 9.4**: `com.android.kotlin.multiplatform.library` for shared modules, `com.android.application`
  (with AGP's built-in Kotlin) for `:androidApp`. compileSdk/targetSdk **37**, minSdk **32**.
- **MVVM**: JetBrains `lifecycle-viewmodel` + Coroutines `StateFlow`.
- **Navigation 3** (`org.jetbrains.androidx.navigation3`) with per-entry ViewModel stores.
- **Koin 4.2** for DI (`koin-compose-viewmodel`).
- **multiplatform-settings** (no-arg) for persistence: SharedPreferences / NSUserDefaults / localStorage.
- **Firebase** Analytics + Crashlytics on Android only.
- Tests: `kotlin.test` + `kotlinx-coroutines-test` in `commonTest`. Coverage: **Kover**. Lint: **ktlint** + Android lint.
- Gradle **9.8** with Kotlin DSL, version catalog, and convention plugins in `build-logic/`.

## Module layout

```
androidApp/            Android application shell (com.android.application): manifest, MainActivity,
                       MoralHazardApplication (Firebase + Koin init), resources, R8 rules.
composeApp/            KMP library: App() root, Navigation 3 host, AppViewModel, the ONE Koin module
                       (di/AppModule.kt), the platform DI bootstrap (di/InitKoin.kt), iOS
                       MainViewController, Web main(). Produces the iOS framework "ComposeApp" and the
                       wasm web bundle (webpack.config.d: the Safari 27.2 workaround, see Gotchas).
core/i18n/             Pure Kotlin: AppLanguage + Localized (text in every language). No Compose.
core/audience/         Pure Kotlin: the Audience groups a card can be about, AudienceTagged + visibleTo(),
                       and the session's hidden groups (AudienceRepository, in memory). No Compose.
core/designsystem/     Theme (black palette, MhTheme.accents strip colours, typography, shapes, animated
                       light/dark), LocalAppLanguage + Localized.text(), shared components (MhBackground,
                       AccentStrip, ChoiceCard, HazardMeter, ResultPanel, GameGlyph, MhIcons...).
                       Re-exports core/i18n (api).
feature/<name>/        One module per feature: agegate, audience, home, dilemma, yesorno, ranking, honest, judge,
                       settings.
build-logic/           Included build with convention plugins (moralhazard.kmp.library/compose/feature).
iosApp/                Hand-authored Xcode project (see Gotchas).
scripts/               CI helpers and offline-check.sh for sandboxed agents.
```

**Why it's split this way**

- **`androidApp` vs `composeApp`**: AGP 9 refuses to apply `org.jetbrains.kotlin.multiplatform` and
  `com.android.application` to the same module. So shared UI/logic lives in a KMP *library*
  (`composeApp`, `com.android.kotlin.multiplatform.library`) and the APK is built by a thin `androidApp`.
- **One module per feature**: features compile in parallel, can't reach into each other (they never
  depend on one another), and keep their domain/data/ui together. `composeApp` is the only module that
  sees all features; it wires navigation and DI.
- **`core/designsystem`** (+ `core/i18n`, `core/audience`): the only things features share. No domain code
  lives in the design system; `core/i18n` is plain Kotlin so domain models may hold `Localized` text, and
  `core/audience` is plain Kotlin so every game's cards can carry the groups they are about, and every game
  can hide the ones the session filtered out.

**Inside every feature module** (commonMain-first, clean architecture):

```
feature/<name>/src/commonMain/kotlin/com/neteinstein/moralhazard/feature/<name>/
  domain/model/        Plain Kotlin models. NO Compose types, ever (no Color, no @Composable).
  domain/repository/   Repository interfaces.
  domain/usecase/      Use cases (operator fun invoke). Pure, injectable Random for anything random.
  data/                Repository implementations and data sources (in-memory content, Settings).
  ui/<Name>Strings.kt  Every UI string of the feature, as `Localized` values (pure Kotlin).
  ui/screens/          <Name>Screen (pulls state from ViewModel) + <Name>Content (stateless) + <Name>ViewModel.
  ui/components/       Feature-private composables.
feature/<name>/src/commonTest/kotlin/...   Tests for domain/data/ViewModel.
```

Theme lives in `core/designsystem/.../ui/theme`, navigation in `composeApp/.../ui/navigation`.

Default **all** code to `commonMain`. Use `androidMain`/`iosMain`/`wasmJsMain` or `expect`/`actual` only
for what a platform genuinely cannot share. Today that is exactly:
`PlatformThemeEffect` (system-bar/window appearance), iOS `MainViewController`, Web `main()`, plus the
Android shell in `androidApp`.

## Conventions

### MVVM
- A **screen** composable (`FooScreen`) gets its ViewModel via `koinViewModel()`, collects
  `state` with `collectAsStateWithLifecycle()`, and passes state + method references down.
- A **content** composable (`FooContent`) is stateless: `state` + callbacks + `modifier`. It is what
  `@Preview`s render. No business logic in composables — compute in the ViewModel or a use case.
- ViewModels expose **one immutable state class** as `StateFlow<FooUiState>`; UI events come back as
  plain method calls (`viewModel.choose(Side.A)`), not event objects.
- ViewModels depend on **use cases**, use cases on **repository interfaces**.
- Randomness is always an injected `kotlin.random.Random` so tests can seed it.

### i18n (English + Portuguese)
- User-facing text is **never** a raw `String` in UI or content: it is a `Localized(en = ..., pt = ...)`
  (`core/i18n`). Content models (dilemmas, deals, cards...) hold `Localized`; UI copy lives in the feature's
  `ui/<Name>Strings.kt`; composables render with `.text()` (reads `LocalAppLanguage`).
- Strings with values are functions returning `Localized` (`fun cardOf(n: Int, total: Int) = Localized(...)`).
  Names, numbers and brand names can use `Localized("same text")`.
- The language comes from Settings (`LanguageMode`: System / English / Português); `App.kt` resolves System
  from `Locale.current` and provides `LocalAppLanguage`. Adding a language = an `AppLanguage` value + a
  field on `Localized`.
- Tests assert content is complete (`Localized.isComplete`) in every language.

### Theme
- Black (dark) or white (light) surfaces; colour comes only from the six strip accents in
  `MhTheme.accents` (red, blue, violet, orange, teal, yellow), one per card type and reused as each game's
  accent. Primary buttons are white-on-black (dark) / black-on-white (light). Text on an accent uses
  `MhTheme.accents.onAccent`.

### Koin
- **Every** registration lives in `composeApp/src/commonMain/.../di/AppModule.kt`. Don't add per-platform
  or per-feature Koin modules.
- The bootstrap (`initKoin`) lives in its own file, `di/InitKoin.kt`, and is called once per platform:
  Android `MoralHazardApplication`, iOS `iOSApp.init()`, Web `main()`.
- `AppModuleTest` resolves every ViewModel from the real graph — add new ViewModels to it.

### Testing
- All shared tests go in `commonTest` with `kotlin.test`. They run on the JVM via the Android host-test
  compilation: `./gradlew testAndroidHostTest`.
- New domain/data code arrives **with tests**. ViewModel tests use `Dispatchers.setMain(UnconfinedTestDispatcher())`
  and in-memory fakes (`MapSettings`, anonymous repository objects).
- Composables are not unit-tested; keep them thin so there's nothing to test.

### Version catalog
- **Every** version is in `gradle/libs.versions.toml`. Never inline a version in a build file — not in
  module scripts, not in `build-logic` (it reads the same catalog).
- Before bumping, confirm the artifact is stable and published for **all** our targets (android, iosArm64,
  iosSimulatorArm64, wasmJs) and compatible with the current Kotlin / Compose Multiplatform versions.
- Kotlin-compiler-coupled plugins (`kotlin`, compose compiler) share the `kotlin` version.

### Commits
Conventional Commits: `feat(dilemma): …`, `fix(ios): …`, `docs(agents): …`, `build(deps): …`, `ci: …`,
`test(dilemma): …`, `refactor(designsystem): …`. Scope = module or area.

## Build & verify

```bash
./gradlew testAndroidHostTest                 # all commonTest suites on the JVM
./gradlew ktlintCheck                         # style (ktlintFormat to auto-fix)
./gradlew :androidApp:lintDebug               # Android lint
./gradlew koverHtmlReport                     # aggregated coverage -> build/reports/kover/html
./gradlew :androidApp:assembleDebug           # APK (needs androidApp/google-services.json, see below)
./gradlew :androidApp:assembleRelease         # R8-minified release (unsigned unless MH_RELEASE_* env set)
./gradlew :composeApp:wasmJsBrowserDevelopmentRun   # Web dev server
./gradlew :composeApp:wasmJsBrowserDistribution     # Web production bundle
open iosApp/iosApp.xcodeproj                  # iOS: build & run from Xcode (macOS only)
```

Local Android builds need `androidApp/google-services.json`. Use your real Firebase file, or for a
throwaway build: `cp androidApp/google-services.json.ci androidApp/google-services.json` (gitignored).

### Sandboxed / cloud agents

Cloud agent containers often **cannot build this project**: `dl.google.com` (Google Maven: AGP,
AndroidX, Compose runtime, Firebase, Android SDK) is typically blocked, there's no emulator, no macOS
for iOS, and Maven Central may rate-limit (HTTP 429). Gradle can't even *configure* the project
without AGP.

What you **can** check offline: run `scripts/offline-check.sh`. It uses a Maven Central mirror to run
ktlint on every file and to compile + test the pure-Kotlin layer (domain, data, ViewModels, navigator)
on the JVM with tiny stubs. It does **not** compile Compose UI, Android, iOS or Web.

**CI on the PR is the real build signal.** Say in the PR's test plan exactly what you couldn't run.

## Content

The canonical copy is the data layer, `feature/*/src/commonMain/.../data/*.kt`, in English and Portuguese.
When adding content follow `.claude/skills/add-game-content`.

**Yes or No? Why?, Rank them!, Are you really honest? and You're the judge and jury!** use the author's later
cards (#61-#128, #179-#194, #195-#232, #233-#272). Ids keep that numbering (`question-NN`, `ranking-NN`,
`confession-NN`, `case-NN`). Same rule as the dilemmas: faithful to the Portuguese original, only obvious typos
corrected. Answer-button labels, top/bottom labels of rankings, and every prompt and verdict around the cards
are in-repo writing.

**The Lesser Evil's dilemmas** (`feature/dilemma/.../data/InMemoryDilemmaRepository.kt`) are imported from the
author's own packs *50 Dilemas para Identificar Preconceitos* and *50 Dilemas Morais Sem Resposta Boa*
(Portuguese original, English translated in-repo). They deliberately cover sensitive themes (disability,
race, religion, sexuality, immigration...) as self-reflection and discussion prompts: there is no right
answer and the game never says one is. Don't soften, censor or "fix" them; keep them faithful to the packs
(only obvious typos were corrected). Moral #11 duplicates prejudice #1 and is kept once. The `MoralValue`
tags and `normative` flags are the in-repo reading that drives the end-of-round portrait. The **Taboo** deck
(`taboo-NN`, numbered as in the author's list, gaps are questions not imported) works like the moral deck: every
option carries a `MoralValue`.

**Audience tags.** Every card about a specific group of people carries those groups (`core/audience`'s
`Audience`), so the audience filter can hide it. The tags live next to each game's content, in
`data/*Audience.kt` (`DilemmaAudience.kt`, `QuestionAudience.kt`, `RankingAudience.kt`, `ConfessionAudience.kt`,
`CaseAudience.kt`): a map from card id to groups, attached by the repository. Tag a card when you add it.
`composeApp`'s `AudienceTagsTest` reads every card's English text and fails if a card mentions a group (by
keyword) without carrying it, or if a group tags no card: extend its keywords when you add a group. Topics
that aren't groups of people (rape, suicide, abortion...) are not tagged.

**The age-gate quiz** (`feature/agegate/.../data/InMemoryRetroQuizRepository.kt`): five objects, each drawn in
code (`ui/components/RetroDrawing.kt`), with the right answer and three decoys. The decoys are original
writing, wrong on purpose.

**Everything else** (lobby, UI copy, reflection questions, verdicts) is **original writing authored in this
repo**. Keep its tone dark, absurd, aimed at the player or at institutions, never mocking real people or
groups. Verdicts describe the player's pattern of choices; they don't declare a choice right or wrong.

## Gotchas

- **AGP 9 + KMP**: never apply `com.android.application` and `org.jetbrains.kotlin.multiplatform` to one
  module. Shared modules use `com.android.kotlin.multiplatform.library`; configure them through the
  convention plugin (`targets.withType<KotlinMultiplatformAndroidLibraryTarget>()`), not an `android {}`
  block at the top level.
- **The JVM unit-test task is `testAndroidHostTest`**, not `testDebugUnitTest`: the KMP-library plugin has
  no build variants. Host tests are only created because the convention plugin calls `withHostTest {}`.
- **`androidApp` uses AGP's built-in Kotlin** — don't add `org.jetbrains.kotlin.android`. It still needs
  `org.jetbrains.kotlin.plugin.compose` and a direct `compose-runtime` dependency for `setContent {}`.
- **iOS Koin init is `InitKoinKt.doInitKoin()`**: Kotlin/Native's Obj-C exporter renames top-level
  functions starting with `init` by prefixing `do`. There's a no-arg `initKoin()` overload so Swift
  doesn't have to pass `nil`.
- **The Xcode project is hand-authored** (`iosApp/iosApp.xcodeproj/project.pbxproj`) — no CocoaPods, no
  xcodegen, no SPM for Kotlin. One app target; a "Compile Kotlin Framework" Run Script phase runs
  `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode` before Swift compiles; the framework is
  found through `FRAMEWORK_SEARCH_PATHS` = `composeApp/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)`
  and linked with `-framework ComposeApp`. `ENABLE_USER_SCRIPT_SANDBOXING = NO` is required for Gradle.
  When adding a Swift file, add a `PBXFileReference`, a `PBXBuildFile`, the group child, and the Sources
  phase entry, with new unique 24-hex IDs. Signing team goes in `iosApp/Configuration/Config.xcconfig`
  (`TEAM_ID`, empty in git).
- **No iosX64** target: it was removed upstream; simulator is arm64-only (`EXCLUDED_ARCHS` excludes x86_64).
- **No emoji / material-icons in UI**: Web has no emoji font (renders tofu) and the material-icons
  artifacts are deprecated. Use `MhIcons` (vector paths) or draw with `Canvas` (`GameGlyph`).
- **multiplatform-settings no-arg on Android** gets its Context via androidx-startup automatically; in
  tests always inject `MapSettings`.
- **Theme vs system bars**: the in-app theme can differ from the OS theme, so `PlatformThemeEffect`
  syncs status-bar icons (Android) / `overrideUserInterfaceStyle` (iOS). On iOS, "System" must clear the
  override or `isSystemInDarkTheme()` will read back our own override.
- **Secrets**: `google-services.json`, `GoogleService-Info.plist`, keystores are gitignored. CI copies
  `androidApp/google-services.json.ci` (a placeholder) unless the `GOOGLE_SERVICES_JSON` secret exists.
  Never commit a real one, and never "fix" CI by committing credentials.
- **Crashlytics mapping upload** is off unless `-Pmh.crashlytics.uploadMapping=true`; it needs real
  Firebase credentials.
- **ktlint**: style is `android_studio` via `.editorconfig`; composables are exempt from function naming;
  `data/**` files may exceed the line length so content strings aren't split mid-sentence.
- **Repositories live only in `settings.gradle.kts`.** The mode is not `FAIL_ON_PROJECT_REPOS` because the
  Kotlin/Wasm plugin registers Node.js/Binaryen download repositories itself; don't add repositories in modules.
- **Configuration cache is on.** Don't read env vars / files eagerly in build scripts; use `providers.*`.
- **Safari 27.2 white page:** `composeApp/webpack.config.d/skiko-no-tail-call.js` works around WebKit bug
  329421 (JetBrains CMP-10986). In Safari 27.2, which every iPhone browser uses, an f32/f64 argument of 0 or 1
  reaches Wasm as NaN once the JIT has optimised a JS function that tail-calls into Wasm. Skiko sends every
  Skia call through such a wrapper, so the app draws its first frames and then only Skiko's white clear. The
  plugin rewrites the wrappers in the emitted bundle so the call is not a tail call, and fails the build if it
  finds no wrapper or leaves one. Playwright's WebKit doesn't have the bug: only a device on 27.2 shows it.
  The same file is in neteinstein/BatchelorPartyBox and neteinstein/GameBox. Delete it once the Safari
  versions in use have the WebKit fix.
- **The audience filter is per session.** `SessionAudienceRepository` is in memory on purpose: the question
  is asked at every start, and the age gate's answer is the only thing persisted. A deal use case must read
  the hidden groups when it deals (`visibleTo(audience.hidden.value)`), not when it is built, or a change in
  Settings won't reach the next round.

## Further reading

- `TECH.md` — stack, module layout, build commands and how the README media (screenshots, /brag video) are made.
- `CI_CD.md` — pipeline jobs, secrets, signing status per platform.
- `.claude/skills/` — packaged recurring tasks (new feature module, new game content, offline verification).
