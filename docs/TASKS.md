# STATUS UPDATE (read this first)

**Done since this file was written:** ending texts (Task 4, using the member's `endings.json` layout), Perfectionist
2x food/decorations + 1.3x score, Viral Post performer fees, strict Walang Fiesta, NPC locations
(`NPC.isFoundAt`, `GameContext.getNpcsHere()`), sleep only at Home, church hints on the day screen.
**All Priority 3 questions are answered:** see `docs/DESIGN_DOC_ISSUES.md`, section "DECISIONS". Treat that table
below as history, not as blocked work.
**Also done:** Task 0 (Spotless formatter check), Task 5 (IDGAF plaza line), Task 6 (Perfectionist tray reroll).
**Day screen (Task 1) is now built, click-based, following the owner's description** (4:3, 800x600): arrows + Go to walk,
click people to talk (Ask shows likes/dislikes as sprites), Buy in shops, Sleep at Home, Padre Theo arranges the procession,
Phone panel lists non-locals to invite. Logic is in `ui/scene` and `ui/layout` (tested); drawing is in `ui/states/DayState`.
**Still missing on the day screen:** ordering outsourced dishes (Lechon) and booking talent by phone, the favor request button,
and the Perfectionist reroll button. Treat these as the rest of Task 1.
**Still to do:** the rest of Task 1, Tasks 3, 7, 8, 9, 10 and the HUMAN tasks.
**Art is 4:3 now:** see `assets/art/README.md` and `assets/art/CREDITS.md` (UI frames are from a pack that forbids redistribution).
**Task 1 note:** for the "Talk" menu use `GameContext.getNpcsHere()` (it already filters by place and time of day).

# TASKS.md — Handana work list

Do tasks **in order**. Read `AGENTS.md` first. Each task says: goal, what exists, what to build, how to know it is done.
Tasks marked **BLOCKED** need an answer from the owner: do not implement, just ask.
Tasks marked **HUMAN** are for the owner, not the agent.

Legend: `path` = under `core/src/main/java/com/handana/` unless it starts with `assets/`, `docs/` or `core/src/test`.

---

## Task 0 — Formatter check (DONE)
**Goal:** make the code style enforceable with one command.
- Add the Spotless Gradle plugin to `core/build.gradle` (or root) with `googleJavaFormat('1.25.2').aosp()` for
  `src/**/*.java`, in both `core` and `lwjgl3`.
- Run `spotlessApply`; the existing code is already formatted so it should produce no or tiny diffs.
- Mention `spotlessApply` / `spotlessCheck` in `README.md`.
**Done when:** `.\gradlew.bat spotlessCheck core:test` passes.

---

# PRIORITY 1 — make the game playable

## Task 1 — Day-screen action menus (MOSTLY DONE, see status above)
**Goal:** the player can actually spend AP: buy, order, invite, book talent, talk, do favors, contact church, sleep.
Right now `ui/states/DayState.java` only supports looking at neighbouring places (arrows), going there (Enter),
`S` sleep and `C` contact church. Marked `TODO(action-menu)`.

**What already exists (do not rewrite):** all actions in `actions/` (`BuyAction`, `OrderAction`, `InviteGuestAction`,
`InviteTalentAction`, `TalkAction`, `FavorAction`, `ContactChurchAction`, `MoveAction`, `SleepAction`), their `canDo` /
`apCost`, price via `context.getPriceCalculator().calculate(item.getBaseCost())`, shop stock via
`context.getData().itemsSoldAt(shop.getSourceCode())`, outsourced dishes = dishes whose `getSource()` is `"OS"`,
talents via `data.getTalents()`, guests via `data.getNonLocals()`, locals via `data.getLocals()`, current phase via
`context.getScheduler().getCurrentPhase(context.getPlayer())`, pending favor via `context.getPendingFavor()`,
to-do via `context.getToDoList()`.

**Build:**
1. A **libGDX-free** class `ui/menu/ActionMenuBuilder` (+ small record `MenuEntry(String label, int apCost,
   boolean enabled, CommandAction action)`) that, given a `GameContext`, returns the list of menu entries for the
   current situation. Rules:
   - In a **shop** (`context.getCurrentPlace() instanceof Shop`): one `BuyAction` per item the shop sells, label
     "Name — N AP", `enabled` = `canDo` and player has enough AP (still show disabled ones greyed).
   - In the **church**: `ContactChurchAction` (disabled with a reason once done).
   - **Phone** (available anywhere, costs no AP to open): submenus for `OrderAction` (OS dishes),
     `InviteGuestAction` (non-locals not yet invited, label "Invite Name"), `InviteTalentAction` (both talents).
   - **Talk**: every local available in the current phase -> two entries `TalkAction(npc, GREET)` and
     `TalkAction(npc, ASK_PREFERENCES)`. (NPC placement by location is a later task; for now anywhere.)
   - **Favor**: if a pending favor exists, a `FavorAction` entry saying who asks and for what.
   - **Home**: `SleepAction`.
   - Also show read-only info: AP, phase, to-do list (required vs optional), counts of trays/seats/guests from `FiestaPlan`.
2. In `DayState`: open the menu with `M` (or a visible button/click), navigate with Up/Down, Enter to run, Esc to close.
   Keep the existing arrow-key place preview. After running an action, show the returned message, refresh the menu.
   Catch `GameException` subclasses and show: not enough AP (exact missing amount), place closed (name + opening phase),
   NPC away (name + when back). Reuse the existing `run(...)` method's handling.
3. Show messages in the existing bottom message line, and the last few lines of `DaySummaryLog`.

**Tests (core/src/test/java/com/handana/ui/ActionMenuBuilderTest.java):** in the grocery you get one entry per GS item;
entries cost the Procrastinator's reduced price; a closed shop/zero AP disables entries; church shows contact only in church;
a pending favor appears for People Pleaser; phone submenu lists 25 non-locals minus invited.
**Done when:** tests pass; owner can run the game, walk Home -> Plaza -> Grocery, open the menu, buy a tray, and see AP drop
and the to-do list change. Say you could not verify the visuals.

## Task 2 — HUMAN: walk the opening flow
Owner runs the game and goes Title -> Menu -> Archetype select -> (name entry for Base Guy) -> Story -> Day. Report crashes,
blank screens, wrong text. Agent: if the owner pastes a stack trace, fix it with a test where possible.

## Task 3 — Fiesta scenes (includes the section 3.4 dialogue data)
**Goal:** `ui/states/FiestaState.java` currently only steps through 7 scene titles. Make it play the fiesta described in
design doc section 3.4. Source text: `docs/HANDANAAA.pdf` pages 32–34 (copy lines **verbatim**, they are Filipino).

**Scenes in order:** (1) church bells at dawn — always. (2) Procession — if church contacted show Padre Theo's line, else
Mama's "walang prusisyon" line. (3) Plaza reveal — one line per **surviving** decoration bought (broken ones don't show);
"None bought" line if none. (4) Food reveal — tray by tray with its star and the star's line. (5) Guests arrive by group
(Child, Teen, Adult, Elder, then the crowd); each guest reacts. (6) Stage — celebrity, local artist, or empty stage.
(7) Closing — score breakdown, then go to `EndingState`.

**Guest reaction rule:** one line per guest, using the **first** trigger that applies, in this order:
allergy, no seat, unfed, dislike, favorite, neutral. Line depends on the guest's `AgeGroup`.
`scoring/core/GuestReactions.analyze(...)` already computes `GuestReaction(guest, favoritesMet, dislikesMet, allergic,
seated, fed)`. Add the **allergen name** to `GuestReaction` (needed for the allergy line: Shellfish/Peanut/Egg/Milk/Soy/Wheat).

**Build:**
1. `assets/data/dialogue.json`: add sections for plaza reveal (by decoration name), food reveal (by star: BROKEN, NONE,
   BRONZE, SILVER, GOLD, PRISMATIC), guest reactions (by trigger and age group), allergy lines (by allergen), stage lines
   (talent roll 1–2, 3–4, 5, celebrity performs, cancel no backup, cancel with backup), procession lines.
2. `data/content/DialogueBank.java`: add small lookup methods for each (e.g. `plazaRevealLine(String decoName)`,
   `foodRevealLine(QualityStar)`, `reactionLine(Trigger, AgeGroup)`, `allergyLine(String allergen)`, `stageLine(...)`).
   Missing keys must fall back to an empty string or a neutral line — never crash. Update `GameDataLoader.dialogue(...)`.
3. `GameEngine.resolveFiesta()` currently returns only `ScoreResult`. Change it to return a new record `FiestaOutcome`
   (`ScoreResult result`, `List<GuestReaction> reactions`, `Map<String,Integer> talentRolls`, `List<Talent> cancelledTalents`).
   Update `FiestaState`, `EngineFlowTest` and any other caller. Keep scoring identical.
4. Put the "which line for this guest" decision in a **libGDX-free** class (e.g. `ui/fiesta/FiestaScript`) that turns a
   `FiestaOutcome` + `DialogueBank` into an ordered list of scene records (title, lines). `FiestaState` just displays them
   (Enter to advance), using the existing renderer.

**Tests:** trigger priority (allergic + no seat -> allergy line); each age group has a line for each trigger; plaza shows only
surviving decorations; stage line chosen by roll (1–2 / 3–4 / 5); church-skipped uses Mama's line; every key in the doc exists
in the JSON (no missing dialogue).
**Done when:** tests pass and the owner sees all 7 scenes with correct text when running a game to the end.

---

# PRIORITY 2 — content from the design doc

## Task 4 — Ending texts (DONE)
**Goal:** the ending screen (`ui/states/EndingState.java`) currently shows only the ending id, score and breakdown.
Add the texts from doc section 3.5 (`docs/HANDANAAA.pdf` pages 35–38), verbatim.

**Data (`assets/data/endings.json`):** add
- `shared`: text for BAD, MEH, GOOD, BEST (the "Pagtaas ng araw ng Linggo…" paragraphs).
- `secret`: text for AMBULANCE_FIESTA, WALANG_FIESTA, LECHON_LANG (these **replace** the normal ending; no archetype line).
- `archetype`: for each archetype key (`BASE_GUY, PROCRASTINATOR, PERFECTIONIST, EFFICIENT, PEOPLE_PLEASER, IDGAF`) a line for
  each of BAD, MEH, GOOD, BEST.
Use the ending ids exactly as in `endings/EndingId.java`.

**Code:** a class `data/content/EndingTexts` loaded in `GameDataLoader` and held by `GameData`; method
`List<String> textFor(EndingId id, String archetypeKey)` returning shared text then the archetype line (normal endings) or
just the secret text (secret endings). Fall back gracefully if something is missing. `EndingState` shows the text(s) above
the score breakdown, with Enter to continue (first the text, then the breakdown).
**Tests:** every archetype has all four normal endings; all three secret endings exist; secret ending returns no archetype
line; unknown archetype key falls back to shared text only.
**Done when:** tests pass; owner sees the right text for a normal and a secret ending.

## Task 5 — IDGAF plaza line (DONE)
In the story, panel 6 (plaza introduction) is different for IDGAF: "Magtanong ka sa mga tao… ay, hindi mo nga pala sila
maiintindihan. Bahala ka na." (doc page 27, verbatim). Add it to `dialogue.json` and make `StoryState` use it only for the
IDGAF archetype (add an archetype-aware `getArrival(archetypeKey)` to `DialogueBank`). Test it.

---

# PRIORITY 3 — BLOCKED until the owner decides

Do **not** implement these. Ask the owner each question (they are explained in `docs/DESIGN_DOC_ISSUES.md`), then wait.
When answered, the owner will tell you which option; the change is usually small.

| # | Question | Where the change would go |
|---|----------|---------------------------|
| B1 | Score components add up to 115, not 100. Keep (clamp hides it) or rebalance? | `scoring/components/*`, `ScoreCalculator` |
| B2 | Prismatic is worth 10 vs Gold 3. Keep or lower to 4? | `model/plan/QualityStar`, `FoodScore` tests |
| B3 | Perfectionist (2x cost) cannot afford a full fiesta. Intended? | `archetypes/Perfectionist` |
| B4 | Which guaranteed event happens on day 4: one at random (now), or all three across the week? | `engine/core/EventManager` |
| B5 | Bagyo: does Canopy also protect Fresh Flowers? Market closure if Bagyo doesn't happen? | `events/guaranteed/Bagyo` |
| B6 | Viral Post price rise: how long? Backup talent timing on the eve of the fiesta? | `ViralPost`, `GameEngine` |
| B7 | IDGAF: do guaranteed events use the double dice? What does "halved" mean for yes/no events? | `archetypes/Idgaf`, events |
| B8 | Walang Fiesta counts "0 AP spent" even if the player did free actions. Keep? | `endings/rules/WalangFiestaRule` |
| B9 | Ambulance Fiesta triggers easily (11 of 45 guests have allergies). Keep 3+? | `endings/rules/AmbulanceRule` |
| B10 | Efficient "BURNOUT ... time of day": what does it do besides AP? What is "Replacement"? | `archetypes/Efficient`, actions |
| B11 | NPC locations: where does each local stand (plaza? their own spots)? | `assets/data/npcs.json`, `TalkAction` |

---

# PRIORITY 4 — remaining mechanics

## Task 6 — Perfectionist tray reroll (DONE; the menu button is part of Task 1)
**Rule (doc 1.6):** the Perfectionist may reroll the quality of **one tray once a day**.
**Build:** `Archetype.canRerollTrays()` (true only for `Perfectionist`); a flag in `GameContext` "reroll used today", reset in
`GameEngine.beginDay()` and saved in `GameContext.toJson/fromJson`; a new `actions/RerollTrayAction(Tray)` (cost 0 AP unless
the owner says otherwise — add that assumption to `DESIGN_DOC_ISSUES.md`) that rolls with
`context.getStarTable().rollStar(tray.getDish().getSource(), isMorning, context.getRoller())` and calls `tray.setStar(...)`.
Offer it in `ActionMenuBuilder`. **Tests:** only Perfectionist can do it; only once per day; resets next day; star changes
using a `FixedRoller`; survives save/load.

## Task 7 — Backup talent (daily-event version only)
When the daily event `TalentCancels` removes a booked talent, let the player pay the **backup fee** (`Talent.getBackupCost()`,
double the normal fee, passed through `PriceCalculator`) to call a replacement. Add pending-backup state to `GameContext`
(saved), a `actions/BookBackupAction`, and show it in the menu. The Viral Post "cancel before the fiesta" case is **BLOCKED on B6**.
**Tests:** cancel -> backup available -> pay -> talent back in plan; not enough AP -> `InsufficientApException`.

## Task 8 — Election takeover: choice screen and sponsor perks
- Detect "event requires a choice and is unresolved": add `GameEngine.isEventAwaitingChoice()`; `DayState` must show a
  choice screen (Candidate A, Candidate B, Stay Neutral) before the day continues, then call
  `engine.chooseElectionSponsor(choice)`.
- Perks (`events/guaranteed/ElectionTakeover.java`, doc 1.10 page 9–10): Candidate A: 5 free trays from the grocery (roll stars
  with source `GS`) and a **free local artist of the player's choice**; Candidate B: 3 free decorations from DecoStore1
  (D1 variants; player chooses) and a **free celebrity chosen randomly from the 3 celebrities**. Both: banner penalty -6
  (already implemented). Neutral: +5 story (already implemented).
- Keep the logic testable: do the granting in `ElectionTakeover.apply(context)`; give it an `ElectionChoice` with the
  player's picks (decorations, artist) as inputs.
**Tests:** A grants 5 GS trays + a local artist; B grants 3 D1 decorations + a celebrity; neutral grants none; story points as before.
Note: the plan stores talent *types*, not named performers; if you need the performer's name for the stage scene, ask the owner.

## Task 9 — Continue / load from the menu
`ui/states/MenuState.java` has only Play and Quit. Add **Continue**, shown only if a save exists.
- Save file location: `Gdx.files.local("save/handana.sav").file()` (a `java.io.File`, which `SaveManager` needs).
- Autosave at the **start of each day** (after `engine.beginDay()`) and at the start of fiesta day, with `engine.save(file)`;
  catch `CorruptedSaveException` and show a message.
- Continue calls `engine.loadOrFallback(file)`, shows `engine.getLastSystemMessage()`, and goes straight to `DayState`
  **without calling `beginDay()` again** (AP is restored from the save).
- Known limitation to fix or document: today's event and pending favor are not saved (`GameContext` has a `TODO(save-v2)`).
  Preferably save "today's event id" and the pending favor and restore them.
**Tests:** extend `ExceptionsAndSavesTest`: save at start of a day, load, same AP/day/place/plan/story points; load a
deleted/garbage file -> new game + message.

---

# PRIORITY 5 — polish

## Task 10 — Sound and music (optional)
Create `ui/assets/AudioCatalog` mirroring `ArtCatalog` (convention-based paths such as `audio/music/title.ogg`,
`audio/sfx/buy.ogg`) and play them from `ui/` only. **Missing files must be silent, never an error**, like the art
placeholders. Document the expected names in `assets/audio/README.md`. No audio files are required.

## Task 11 — HUMAN: replace `@Author` placeholders
Owner provides real names. Agent then replaces `name = "TBD"` everywhere; classes written by several people get repeated
`@Author` annotations (see `scoring/core/ScoreCalculator.java`). `ExceptionsAndSavesTest` checks the repeatable annotation.

## Task 12 — HUMAN: art
Real pixel art goes in `assets/art/...` by file name; no code changes. Checklist: `assets/art/README.md`
(regenerate with `python3 tools/generate_art_checklist.py` after adding NPCs/dishes).

## Task 13 — HUMAN: design doc section 4
The doc jumps from section 3 to section 5 ("Go to 4." then nothing). Owner to supply or confirm it is not needed.
