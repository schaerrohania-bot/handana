# AGENTS.md — Handana (libGDX fiesta-planning game)

Read this fully before changing anything. Task list is in `docs/TASKS.md`.

## What this project is
A Java 17 / libGDX game. The player has 5–8 prep days with action points (AP), buys food and
decorations, invites guests, then a fiesta is scored 0–100 and an ending is shown.
The design document is the source of truth: `docs/HANDANAAA.pdf` (owner: add it to the repo if missing).
Known problems and open questions in the design doc: `docs/DESIGN_DOC_ISSUES.md`.

## Commands (Windows PowerShell needs the `.\` prefix; macOS/Linux use `./gradlew`)
```
.\gradlew.bat core:test        # run all unit tests (must stay green)
.\gradlew.bat lwjgl3:run       # open the game window (a human has to look at it)
```
- Tests run with working directory `core/` and read the real data from `../assets/data`.
- You cannot see the game window. Never claim a screen "looks right". Say what you changed and ask the owner to run
  `lwjgl3:run` and report what they see.

## Architecture rules (do not break these)
1. **Only `com.handana.ui` and the `lwjgl3` module may import `com.badlogic.*`.** Everything else is plain Java so it can
   be unit tested without a window. If you need libGDX logic that could be pure, put the pure part outside `ui` and test it.
2. **Content lives in JSON, not code**: `assets/data/{items,npcs,events,dialogue,endings}.json`. A new dish, NPC, event
   or line of dialogue is a data row. Loaders fail loudly on bad data on purpose.
3. **The screens only talk to `GameEngine`** (`engine/core/GameEngine.java`, a facade). Do not make screens reach into
   scoring, events or pricing directly.
4. **Everything the player does is a `CommandAction`** (`actions/`). `perform()` runs: `canDo` -> `validate` (no AP spent
   yet) -> pay AP -> `execute` -> notify observers. Put "can fail with a message" checks in `validate`, so a refused
   action never costs AP. `canDo` false means a programming error if `perform` is still called (UI must check first).
5. **Dice go through the `Roller` interface** (`engine/contracts/Roller.java`). Player dice: `context.getRoller()`
   (IDGAF rolls twice, keeps best). Random-event dice: `context.getEventRoller()` (always plain). Tests inject
   `FixedRoller` / lambdas via `context.useRoller(...)`. Never call `new Random()` or `Math.random()` in game code.
6. **Prices only through `PriceCalculator`** (`context.getPriceCalculator().calculate(base)`). Never multiply costs by hand.
7. **Rule failures are `GameException` subclasses** (checked): `InsufficientApException`, `PlaceClosedException`,
   `NpcUnavailableException`, `CorruptedSaveException`. `DayState` catches them and shows a message.
8. **Scoring is a list of small `Evaluatable` classes** summed by `ScoreCalculator`. A new score rule = one new class.
9. **Saves**: anything that must survive a save implements `Savable` (JSON via Gson) and is passed to
   `SaveManager` in `GameEngine.save/loadOrFallback`. If you add game state, decide whether it must be saved and add a test.

## Code conventions
- **Format with google-java-format 1.25.2 in AOSP style (4-space indent)**. Run the formatter on every file you touch.
  Use `.\gradlew.bat spotlessApply` to format and `.\gradlew.bat spotlessCheck` to check.
- **Every class** (including tests' helpers, not test classes) has the annotation
  `@Author(name = "TBD", date = "YYYY-MM-DD")` (`com.handana.annotations.Author`). Use today's date.
- **Every class has a one-line comment; every non-trivial method has a short plain-English comment.** Keep them simple.
  Do not comment trivial getters or `@Override` methods whose class comment already explains them.
- No magic numbers in game rules if the design doc names them: use a named constant or a data value.
- No unused imports, no `System.out.println` in game code, no `TODO` without a tag like `TODO(action-menu)`.
- Keep the `-Xlint:all` build warning-free.

## Testing rules
- **Write the test first** for any rule or logic (red -> green -> refactor). JUnit 5, in `core/src/test/java/...`, same
  package folder as the class under test. Use `TestData.get()` (`core/src/test/java/com/handana/TestData.java`) to load
  the real game data.
- All existing tests (133 at the time of writing) must keep passing. If a task changes a method signature that tests
  use, update those tests in the same change and say so.
- Do not test trivial getters. Parameterize boundary tests (`@ParameterizedTest`).
- UI classes cannot be unit tested; keep them thin and move decisions into testable classes.

## How to work
- One task at a time, from `docs/TASKS.md`, in the order listed. Do not start a task marked **BLOCKED**.
- Make small commits with clear messages (`git add .`, `git commit -m "..."`). Do not force-push.
- When a task is done, reply with: what changed (files), the test results, what the owner must check by running the
  game, and any assumption you had to make. Never silently change a design rule; if the doc is unclear, add it to
  `docs/DESIGN_DOC_ISSUES.md` and ask.
- Do not rename packages or move existing classes unless a task says so.
