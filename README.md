# Handana (libGDX skeleton)

A fiesta-planning game: 5-8 prep days, action points, a random event, then a scored fiesta.
This is a **working skeleton**: the rules from the design doc run end to end and are unit tested; the screens are
simple and use placeholder art until real art is dropped in.

## Run it

1. Install JDK 17 or newer and Gradle (or let your IDE import it).
2. In the project folder run `gradle wrapper` once (creates `gradlew`), then:
   * play: `./gradlew lwjgl3:run`
   * tests: `./gradlew core:test`
3. IntelliJ IDEA: *Open* the folder and pick `build.gradle` ("Open as project"). Eclipse: *Import > Gradle project*.

Controls today: Enter/Space/tap to advance; arrows to look at neighbouring places, Enter to go there; `S` sleep;
`C` contact church (while standing in the church).

## Layout

```
assets/
  data/        items, npcs, events, dialogue, endings (.json): ALL game content lives here
  art/         drop pictures here by name (see art/README.md for the full checklist)
core/src/main/java/com/handana/
  archetypes/  the six player types          events/    daily + guaranteed events
  actions/     everything the player does    scoring/   components, penalties, ScoreCalculator
  engine/      GameEngine (facade), dice, time, pricing, saving
  model/       items, npcs, places (town map), plan, player
  data/        loaders + factories (no libGDX)            endings/  ending rules + selector
  ui/          the ONLY libGDX-aware code: states, renderer, asset loading
lwjgl3/        desktop launcher
tools/         generate_art_checklist.py
docs/          DESIGN_DOC_ISSUES.md  <- read this: problems and open questions in the design doc
```

## Adding art later (no code changes)

Put a PNG with the exact name in the right folder; the game picks it up. `assets/art/README.md` lists all 125
expected files, generated from the data (re-run `python3 tools/generate_art_checklist.py` after adding NPCs or
dishes). Virtual screen is 640x360, scaled 2x on a 1280x720 window with nearest-neighbour filtering.
Missing files show a coloured placeholder. Day/night tints and the rain veil are drawn by code over a single
background per place, so you never need to draw those variants.

## Adding content

A dish, NPC, decoration or event is a row in the JSON file, not code. The loader fails loudly on unknown event
ids or bad data, so mistakes show up at startup.

## libGDX and platform notes

* Targets **libGDX 1.14.x** (set in `gradle.properties`). Check it is still the latest and bump if needed.
* **Desktop: yes.** Android: should work, but the code uses Java 17 features (records, switch expressions,
  pattern matching) so you need a recent Android Gradle Plugin with desugaring. HTML/GWT: **no**, Gson relies on
  reflection and GWT cannot compile these Java features. (TeaVM may be an option later.)
* Game logic never touches libGDX, so tests run without a window.
* On macOS the launcher adds `-XstartOnFirstThread` automatically.

## Status: done vs TODO

Done and tested: wake-up/AP/phases, all six archetypes, price chain, star table, all events, scoring, penalties,
endings (normal + secret), saving/loading, data loading, town map, and the main actions (move, buy, order, talk, invite, book, church, favor, sleep).
Still to build (marked `TODO(...)` in the code): per-place action menus in `DayState`, fiesta scene drawing,
ending texts, election sponsor perks and choice screen, backup talent, Perfectionist tray reroll, NPC placement,
sound. See `docs/DESIGN_DOC_ISSUES.md` for rules that need your decision first.

## Authors

Every class carries `@Author(name = "TBD", ...)` as the doc requires (5.6). Replace `TBD` with real names:
repeat the annotation for classes written by several people (see `ScoreCalculator`).
