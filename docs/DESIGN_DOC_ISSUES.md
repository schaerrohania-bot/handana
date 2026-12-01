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
