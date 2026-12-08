# Problems found in the design doc (HANDANAAA.pdf)

Found while turning the doc into code. Each one says what the skeleton does **right now**, so nothing is
silently guessed. Items marked **DECIDE** need an answer from you; changing the answer is usually a one-line change.

## A. Contradictions and numbers that do not add up

1. **DECIDE: score components add up to 115, not 100.** Procession 15 + Food 20 + Seating/Deco 15 +
   Entertainment 15 + Likes 40 + Story 10 = 115, but the table header says "Max (100)". The clamp hides it, but a
   fiesta can lose 15 points and still get a perfect score. Likes alone are 40% of the grade, and the cap of 40 is
   easy to hit (20 locals x 2 likes = 40 before any non-local).
   *Now:* implemented exactly as written, then clamped to 0-100.
2. **Entertainment parts add up to 19, but the cap is 15.** Pabitin 2 + Karaoke 2 + Local artist 5 + Celebrity 10.
   *Now:* summed, then capped at 15.
3. **DECIDE: Prismatic is worth 10, Gold is 3.** In the food-quality average, one prismatic tray among nine bronze
   trays scores 6.3/10, while ten bronze trays score 3.3/10 (a prismatic is worth 3.3 gold trays). If that is not
   intended, make Prismatic 4.
4. **DECIDE: Perfectionist cannot afford a full fiesta.** Feeding and seating 81 guests costs roughly 260 AP at base
   prices (17 trays + 17 chair sets); Perfectionist pays 2x and has about 350 AP in a week, so full coverage is
   impossible. The 1.2x score bonus may not make up for it. Intentional?
5. **Two sources of truth for dish likes.** The food list has a "Liked by" age-group column, and every NPC also has
   their own favorites. They disagree twice: Leah (Teen) likes Fresh Lumpia, listed as Elder-only; Tita Lyn (Adult)
   likes Valenciana, listed as Child/Teen/Elder.
   *Now:* the NPC lists are the truth; the group column is ignored. Recommend deleting the column.
6. **Section 4 is missing.** Section 3 ends with "Go to 4." and the doc jumps to section 5. Probably UI/art/audio.
7. **Names differ.** Leila (1.6) vs Lei (3.1); Niña vs Nina; "HeavenChristmas" vs "Heaven Christmas".
   *Now:* Leila, Niña, "Heaven Christmas".
8. **The `*` after most NPC names is never explained.** Vendors say "availability is based on their shop", which does
   not explain it for locals. Assumed to mean "has no sprite yet"; ignored by the code.

## B. Rules the doc leaves open

9. **DECIDE: which guaranteed event happens?** Three are listed (Bagyo, Viral Post, Election) but there is one slot,
   day 4. *Now:* one is picked at random, so a single playthrough only ever sees one of the three.
   "Middle of the week" is also undefined for other lengths: *now* day (total+1)/2, i.e. 3 of 5 and 4 of 8.
10. **Bagyo.** "Rainy all day" but damage "at the end of a guaranteed day": *now* rain theme all day, damage when the
    day ends. Does the Canopy also protect Fresh Flowers? *Now:* no (flowers are always lost; canopy only skips
    the d20 rolls). Market closes for good after the Bagyo day; if Bagyo does not happen, the market stays open.
11. **Viral Post.** How long do prices stay +30%? *Now:* for the rest of the game. When can the player pay for a
    "backup" if talent cancels on the eve of the fiesta, with no days left to spend AP? *Now:* the cancel
    happens, no backup (marked TODO).
12. **IDGAF.** "Daily events do not count" for double rolls: *now* every event roll (including Bagyo) uses plain
    dice. "Halved/doubled" works for numbers (price, donation) but not for yes/no events: *now* a halved bad event
    happens 50% of the time. Shop out of stock, power outage and relative favor are not scaled yet.
13. **Efficient "BURNOUT ... decrease of AP and time of day".** "Time of day" is undefined. *Now:* only AP drops
    (90, 80, ...).
14. **"Replacement" costs AP (section 1.4)** but is never defined (re-buying a broken item? backup talent?).
    `PlaceItemAction` is also in the class list with no player-facing meaning (buying already adds the item).
    *Now:* not built; `PlaceItemAction` removed to avoid double-adding items.
15. **Price rounding is never specified** (the test list mentions "the rounding rule"). *Now:* round half up once at
    the end, and never below 1 AP for anything that costs something.
16. **Favor bonus size** is "small". *Now:* +1 story point per favor (not for People Pleaser).
17. **Story score max 10** has only two sources: Election neutral (+5) and favors. 3.3 "Story Events" is empty
    (`[SAM]`). Without more story events, 10 is hard to reach.
18. **Walang Fiesta** triggers on "0 AP spent". Contacting the church is free, so a player who only does free
    things (talk, invite, church) still gets the "nothing happened" ending. *Now:* literal.
19. **Ambulance Fiesta** (3+ allergic guests served their allergen) is easy to trigger by accident: 11 of the 45
    named guests have allergies, and Wheat/Milk/Egg are in many dishes. *Now:* any tray containing a guest's
    allergen counts them as affected, whether or not they would eat it.
20. **NPCs have no location.** Only time-of-day availability. Where does each local stand? *Now:* anyone available in
    the current phase can be talked to anywhere (marked `TODO(npc-placement)`).
21. **Which decorations are "kinds"?** Only Pabitin and Karaoke are excluded, so both chair sets count toward the
    "+2 per kind" decoration score even though they are seating. *Now:* as written.

## C. Content that is in the doc but not in the data files yet

22. Ending texts (3.5), guest reaction lines, plaza reveal lines, food reveal lines, stage lines and allergy
    reactions (3.4) are not in `dialogue.json` / `endings.json`. The loader and screens are ready for them.
23. The archetype pros/cons text for the select screen is now in `dialogue.json` (`archetypeInfo`), because the
    five-file list in 5.5 had nowhere to put it.

## DECISIONS (owner-approved)

- **Perfectionist cost (C + D combined):** 2x AP on food and decorations only. Booked talent costs normal AP.
  Score multiplier raised from 1.2x to 1.3x (applies to every component except Likes, as before).
- **Viral Post:** +15 unnamed visitors, every shop's prices +30% for the rest of the game, AND booked performer
  fees +30% for the rest of the game.
- **Bagyo:** Canopy Tent protects decorations from breaking (fresh flowers are still lost). Market closes for good.
  The next day starts with 20 less AP.
- **IDGAF:** dice rolled twice, keep the better. Good events doubled, bad events halved. For yes/no events,
  "halved" means the event happens half the time.
- **Prismatic:** stays at 10 points. Gold stays at 3.
- **Score components** may add up to 115; the total is capped at 100. Keep.
- **Guaranteed event:** one of the three, chosen at random (1 in 3 each). Keep.
- **Walang Fiesta (strict):** earned only if the player spent 0 AP AND did nothing that scores. Contacting the
  church counts as doing something, so it does NOT earn Walang Fiesta.
- **Efficient burnout:** minus 10 AP per day (day 1: 90, day 2: 80, ...). Nothing else.
- **Replacement:** rebuying the same item (for example, a broken decoration) at the normal price.
- **NPC locations:** townspeople and local artists are at the Plaza. Padre Theo is at the Church.
  Vendors are at their own shops. Non-locals and celebrities are reached by phone from anywhere.
- **Sleep:** only at Home.
- **Church:** contacted with C while standing inside the church, during morning or noon only.

## Implementation notes for the decisions above

- **Perfectionist:** `Perfectionist.getCostMultiplier(PriceCategory)` returns 1.0 for talent and 2.0 for food and
  decorations; score multiplier is 1.3. Prices go through `PriceCalculator.calculate(Item)`, which works out the kind.
- **Viral Post:** one +30% modifier on the shared price chain, so shop prices AND performer fees both rise. Covered by a test.
- **Walang Fiesta:** needs 0 AP spent AND `ScoreResult.didNothingThatScores()` (church never contacted, nobody invited).
  **Known edge, please decide:** picking "Stay Neutral" in the Election Takeover gives +5 story points for free, which
  is not counted as "doing something". Say if it should be.
- **NPC locations:** `NPC.isFoundAt(Place)`. Locals and local artists: Plaza. Padre Theo: Church. Vendors: their own shop.
  Tita Jo (outsourced), non-locals and celebrities: anywhere (phone). `TalkAction.canDo` requires the NPC to be at the
  player's place; `GameContext.getNpcsHere()` lists who can be talked to. Local artists can be seen at the Plaza in the
  model but are NOT offered in `getNpcsHere()` (no local-artist features yet, as requested).
- **Ending texts:** read from the member's `endings.json` layout (`sharedTexts`, a `text` on each secret ending, one list
  per archetype named like "BaseGuy" / "People Pleaser"). The member's texts match the design doc. One curly apostrophe
  (isa’t isa) was changed to a straight one because libGDX's default font cannot draw it.

- **Perfectionist tray reroll (assumption):** the doc says "rerolls one quality of a tray once a day" but not what it
  costs. Implemented as **0 AP**, once per day (resets when a new day begins), the new star always replaces the old one
  (even if worse), and it is rolled on the same table as buying from that source (Public Market uses the morning table
  only in the morning). Tell me if it should cost AP or keep the better star.
- **IDGAF plaza line:** only Mama's second quote changes ("Magtanong ka sa mga tao... ay, hindi mo nga pala sila
  maiintindihan. Bahala ka na."); her first quote and the bus-stop panel stay. Written with three dots (...) instead of
  the single ellipsis character because the default font cannot draw it.

## Day-screen UI: assumptions to check (from the owner's description)

- **Shop layout:** the description says the vendor is "on the right" and the items "on the right" too. Built as
  **vendor on the right, items on the left** in a 4x3 grid of item frames. Tell me if it should be the other way round.
- **Aling Lisa (Mama) is at Home**, not on the plaza. But the data says she is not around in the **morning**
  (Morning x, Noon /, Night /), so Home is empty of people on the morning. Should Mama always be at Home?
- **Padre Theo** has Ask (likes/dislikes) and Arrange procession. Vendors only have a greeting (they have no preferences).
- **IDGAF** gets the useless ask-around line and no like/dislike sprites and no allergy note.
- **Phone:** only the non-local list and Invite are built. Ordering outsourced dishes (Lechon!) and booking a local artist or
  celebrity are NOT reachable from the screen yet. Say where those should live (the phone is my suggestion).
- **Phone invite message** ("Hello po! Inaanyayahan ko po kayo sa fiesta namin sa Linggo. Makakapunta po ba kayo?") is my
  wording, in `assets/data/dialogue.json` as `phoneInvite`. Please replace it with your own. The reply is each guest's greeting.
- **Local artists** can be seen at the plaza in the data but are not shown on the screen yet (as asked).
- **Map:** the current "you are here" place and the place you are looking at can differ; Go only works for a neighbouring place.
- **Art placeholders:** every missing sprite is drawn as a coloured block with its name on it (NPC portraits, item icons, other
  place backgrounds). The plaza background and the UI frames are real art.
