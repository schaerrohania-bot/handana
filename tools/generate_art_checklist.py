#!/usr/bin/env python3
"""Regenerates assets/art/README.md from the game data, so the art checklist never goes stale.

Run from the project root:  python3 tools/generate_art_checklist.py
File names follow the same rule as com.handana.util.Slug (lowercase, non-alphanumerics -> '_').
"""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "assets" / "data"


def slug(text):
    return re.sub(r"^_+|_+$", "", re.sub(r"[^a-z0-9]+", "_", text.lower()))


def main():
    npcs = json.loads((DATA / "npcs.json").read_text(encoding="utf-8"))
    items = json.loads((DATA / "items.json").read_text(encoding="utf-8"))
    out = ["# Art checklist\n",
           "Drop a PNG with the exact name into the folder and the game uses it automatically. "
           "**Nothing in the code needs to change.** Until a file exists, the game draws a coloured placeholder, "
           "so the whole game is playable with zero art.\n",
           "- The game is **4:3**. Virtual screen **800 x 600**; the art is drawn on a **400 x 300** pixel grid and shown at exactly 2x "
           "(a 1600x1200 PNG, 4x, also works: it is scaled down by exactly 2). Full screen (F11) keeps 4:3 with black bars.",
           "- PNG, with transparency where needed. Textures use *nearest-neighbour* filtering, so pixel art stays crisp.",
           "- Portraits and icons are scaled by code; draw them at clean multiples (e.g. 64x64 portraits, 32x32 icons).",
           "- Names come from the game data: adding an NPC or dish to the JSON adds a new expected file here "
           "(re-run `tools/generate_art_checklist.py`).",
           "- **Tints are not art**: warm morning, bright noon, dark-blue night and the rain veil are drawn by code "
           "over ONE background per place.",
           "- UI frames (`ui/window`, `button*`, `slot`) come from the Sprout Lands pack: see `art/CREDITS.md` for the licence limits.",
           "- Optional pixel font: `art/fonts/pixel.fnt` (+ its png). If missing, libGDX's default font is used.\n"]

    def section(title, folder, names, note):
        out.append(f"\n## {title}  (`art/{folder}/`, {note})\n")
        for n in names:
            done = (ROOT / "assets" / "art" / folder / f"{n}.png").exists()
            out.append(f"- [{'x' if done else ' '}] `{n}.png`")

    section("UI", "ui", ["title_background", "title_logo", "icon_128"], "background 800x600, logo about 300x130")
    section("Place backgrounds", "places",
            ["home", "town_plaza", "church", "grocery_store", "public_market", "deco_store_1", "deco_store_2"], "800x600, or 400x300 native pixel art")
    section("Story panels", "story", [f"panel_{i}" for i in range(1, 7)],
            "800x600 full screen (a text box covers the bottom 170px); 1-3 shared, 4 = archetype panel, 5-6 = Day 1 arrival")
    section("Archetypes", "archetypes",
            ["base_guy", "procrastinator", "perfectionist", "efficient", "people_pleaser", "idgaf"], "sprite about 80x100")
    section("Endings", "endings",
            ["ambulance_fiesta", "walang_fiesta", "lechon_lang", "best", "good", "meh", "bad"], "800x600")
    section("Local NPC portraits", "npcs", [slug(n["name"]) for n in npcs["locals"]], "64x64")
    section("Non-local NPC portraits", "npcs", [slug(n["name"]) for n in npcs["nonLocals"]], "64x64, same folder")
    others = ([npcs["priest"]["name"]] + [v["name"] for v in npcs["vendors"]]
              + [c["name"] for c in npcs["celebrities"]] + [a["name"] for a in npcs["localArtists"]])
    section("Padre, vendors, celebrities, local artists", "npcs", [slug(n) for n in others], "64x64, same folder")
    section("Item icons", "items", sorted({slug(i["name"]) for i in items}), "32x32")

    (ROOT / "assets" / "art" / "README.md").write_text("\n".join(out) + "\n", encoding="utf-8")
    print("Wrote assets/art/README.md")


if __name__ == "__main__":
    main()
