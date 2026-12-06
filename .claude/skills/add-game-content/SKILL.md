---
name: add-game-content
description: Add or edit copy (Lesser Evil dilemmas, reflection questions, portrait verdicts, home greetings) in Moral Hazard's data layer while keeping tests and tone intact. Use when asked to write more content for a game.
---

# Add game content

Copy lives in code, in **English and Portuguese** (`Localized(en = ..., pt = ...)`). The canonical files:

| Content | File |
|---|---|
| Lesser Evil dilemmas + reflection questions | `feature/dilemma/src/commonMain/.../data/InMemoryDilemmaRepository.kt` |
| Lesser Evil portrait verdicts | `feature/dilemma/src/commonMain/.../data/Verdicts.kt` |
| Lobby greetings / game blurbs | `feature/home/src/commonMain/.../data/StaticGameCatalogRepository.kt` |
| Yes or No? Why? cards, why prompts, verdicts | `feature/yesorno/src/commonMain/.../data/InMemoryQuestionRepository.kt` |
| Rank them! cards, justify prompts, verdicts | `feature/ranking/src/commonMain/.../data/InMemoryRankingRepository.kt` |
| Are you really honest? confessions, room prompts, verdicts | `feature/honest/src/commonMain/.../data/InMemoryConfessionRepository.kt` |
| You're the judge and jury! cases, aftermaths, verdicts | `feature/judge/src/commonMain/.../data/InMemoryCaseRepository.kt` |
| Age gate copy | `feature/agegate/src/commonMain/.../ui/AgeGateStrings.kt` |
| Age gate quiz (objects, answers, decoys) | `feature/agegate/src/commonMain/.../data/InMemoryRetroQuizRepository.kt` |
| Groups each card is about (audience filter) | `feature/<game>/src/commonMain/.../data/*Audience.kt` |

## Rules

- **Every entry needs both languages.** Tests fail on a blank `en` or `pt` (`Localized.isComplete`). Write
  natural European Portuguese (tu form, "telemóvel", "ecrã"), not a word-for-word translation.

- **Invariants enforced by `init` blocks and tests** — keep them true:
  - Dilemma: unique `id` (`prejudice-NN` / `moral-NN`, the number from the author's pack), 2..3 options,
    each option a short first-person answer ("I hire...", "Contrato...").
  - `Deck.Prejudice` options carry no `value`; at most one is `normative` (the candidate who fits the social
    "norm"). Leave both un-flagged when neither trait is the norm (e.g. left vs right).
  - `Deck.Moral` and `Deck.Taboo` options each carry the `MoralValue` they put first and are never `normative`.
  - `VerdictCopy` has a verdict for every `MoralValue`; verdict titles are distinct.
  - Tests pin the deck sizes (50 prejudice, 49 moral, 36 taboo) and the count of prejudice dilemmas with a norm:
    update them when you add dilemmas.
  - The other games' tests pin their card ids (`question-61..128`, `ranking-179..194`, `confession-195..232`,
    `case-233..272`): update the ranges when you add cards. Rankings have 3..8 distinct items; yes/no cards
    have 0 (open) or 2..4 answers; judge cases have two different rulings.
- **Tag every new card about a specific group of people** in its game's `data/*Audience.kt` (card id ->
  `setOf(Audience...)`), so the audience filter can hide it. `composeApp`'s `AudienceTagsTest` fails when a
  card's English text mentions a group by keyword without the tag. A new group goes in `core/audience`'s
  `Audience` (both languages) and gets keywords in that test.
- **Dilemma tone**: the dilemmas come from the author's packs and keep their themes (see AGENTS.md
  "Content"); translate faithfully and don't soften them. No "right answer" in the copy.
- **Original copy tone** (lobby, verdicts, reflections): dark and absurd, aimed at the player, bureaucracy
  or cosmic irony. Never mocking real people or groups. No slurs, no self-harm encouragement.
- No emoji (Web can't render them). Use plain ASCII hyphens/quotes.
- Keep each string on one line; `data/**` and `ui/*Strings.kt` files are exempt from ktlint's line length.
- Don't "clean up" or reword existing entries unless asked — tests may reference them.

## Verify

`./gradlew :feature:<module>:testAndroidHostTest :composeApp:testAndroidHostTest` (or
`scripts/offline-check.sh` in a sandbox).
Commit as `feat(<module>): add N <things>`.
