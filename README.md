# Moral Hazard

Dark-humour games about poor choices, for **Android, iOS and the Web** — one Kotlin Multiplatform +
Compose Multiplatform codebase.

- **The Lesser Evil** (*O Mal Menor*) — 135 dilemmas with no good answer. Three decks: *Equally Qualified*
  (two equal candidates, one trait apart: who do you hire?), *No Good Answer* (moral dilemmas where every
  way out costs someone) and *Taboo* (the questions people only answer in their heads). Choose, or refuse
  to; sit with a reflection question; end with a portrait of how often you picked the "norm", which values
  you put first, and how often you dodged.

- **Yes or No? Why?** (*Sim ou Não? Porquê?*) — 68 very incorrect questions. Answer, then justify yourself out loud.
- **Rank them!** (*Ordena-os!*) — 16 lists of things you'd rather not compare. Drag them into your order and defend it.
- **Are you really honest?** (*És mesmo honesto?*) — 38 confessions. The room stamps each one Believed or Doubted.
- **You're the judge and jury!** (*És juiz e júri!*) — 40 cases, two huge buttons, no good ruling.

It's a game for adults: the app asks before letting anyone in (and minors get a dilemma they can't win).

**Play it in the browser:** https://neteinstein.github.io/Moral-Hazard/ (deployed from `main`).

Every screen and all content are in **English and Portuguese** (System / English / Português in Settings).
Black theme, with one strip colour per deck. All scenarios are fiction.

## Quick start

```bash
cp androidApp/google-services.json.ci androidApp/google-services.json   # or your real Firebase file
./gradlew :androidApp:installDebug                                      # Android
./gradlew :composeApp:wasmJsBrowserDevelopmentRun                       # Web
open iosApp/iosApp.xcodeproj                                            # iOS (macOS + Xcode)
./gradlew testAndroidHostTest ktlintCheck                               # tests + style
```

- Architecture, conventions and gotchas: [AGENTS.md](AGENTS.md)
- Pipeline, secrets and signing: [CI_CD.md](CI_CD.md)
