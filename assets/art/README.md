# Art checklist

Drop a PNG with the exact name into the folder and the game uses it automatically. **Nothing in the code needs to change.** Until a file exists, the game draws a coloured placeholder, so the whole game is playable with zero art.

- The game is **4:3**. Virtual screen **800 x 600**; the art is drawn on a **400 x 300** pixel grid and shown at exactly 2x (a 1600x1200 PNG, 4x, also works: it is scaled down by exactly 2). Full screen (F11) keeps 4:3 with black bars.
- PNG, with transparency where needed. Textures use *nearest-neighbour* filtering, so pixel art stays crisp.
- Portraits and icons are scaled by code; draw them at clean multiples (e.g. 64x64 portraits, 32x32 icons).
- Names come from the game data: adding an NPC or dish to the JSON adds a new expected file here (re-run `tools/generate_art_checklist.py`).
- **Tints are not art**: warm morning, bright noon, dark-blue night and the rain veil are drawn by code over ONE background per place.
- UI frames (`ui/window`, `button*`, `slot`) come from the Sprout Lands pack: see `art/CREDITS.md` for the licence limits.
- Optional pixel font: `art/fonts/pixel.fnt` (+ its png). If missing, libGDX's default font is used.


## UI  (`art/ui/`, background 800x600, logo about 300x130)

- [ ] `title_background.png`
- [ ] `title_logo.png`
- [ ] `icon_128.png`

## Place backgrounds  (`art/places/`, 800x600, or 400x300 native pixel art)

- [ ] `home.png`
- [x] `town_plaza.png`
- [ ] `church.png`
- [ ] `grocery_store.png`
- [ ] `public_market.png`
- [ ] `deco_store_1.png`
- [ ] `deco_store_2.png`

## Story panels  (`art/story/`, 800x600 full screen (a text box covers the bottom 170px); 1-3 shared, 4 = archetype panel, 5-6 = Day 1 arrival)

- [ ] `panel_1.png`
- [ ] `panel_2.png`
- [ ] `panel_3.png`
- [ ] `panel_4.png`
- [ ] `panel_5.png`
- [ ] `panel_6.png`

## Archetypes  (`art/archetypes/`, sprite about 80x100)

- [ ] `base_guy.png`
- [ ] `procrastinator.png`
- [ ] `perfectionist.png`
- [ ] `efficient.png`
- [ ] `people_pleaser.png`
- [ ] `idgaf.png`

## Endings  (`art/endings/`, 800x600)

- [ ] `ambulance_fiesta.png`
- [ ] `walang_fiesta.png`
- [ ] `lechon_lang.png`
- [ ] `best.png`
- [ ] `good.png`
- [ ] `meh.png`
- [ ] `bad.png`

## Local NPC portraits  (`art/npcs/`, 64x64)

- [ ] `mang_tomas.png`
- [ ] `aling_lisa.png`
- [ ] `marie_joy.png`
- [ ] `abigail.png`
- [ ] `princess_mae.png`
- [ ] `aling_baby.png`
- [ ] `mang_lito.png`
- [ ] `mutya.png`
- [ ] `lola_luningning.png`
- [ ] `mang_jm.png`
- [ ] `tito_rei.png`
- [ ] `leah.png`
- [ ] `carmelita.png`
- [ ] `aling_imelda.png`
- [ ] `ate_kris.png`
- [ ] `peter.png`
- [ ] `ivan_jay.png`
- [ ] `kzlyr.png`
- [ ] `mak_mak.png`
- [ ] `gng_bangs.png`

## Non-local NPC portraits  (`art/npcs/`, 64x64, same folder)

- [ ] `tita_marisol.png`
- [ ] `ate_jamela.png`
- [ ] `denmark.png`
- [ ] `lola_anghelita.png`
- [ ] `alex.png`
- [ ] `tito_dabid.png`
- [ ] `tita_elisya.png`
- [ ] `xane.png`
- [ ] `venezia.png`
- [ ] `raffy_iii.png`
- [ ] `ate_kons.png`
- [ ] `rene_julian.png`
- [ ] `mang_tikoy.png`
- [ ] `lola_roan.png`
- [ ] `jad.png`
- [ ] `tala.png`
- [ ] `tito_bangs.png`
- [ ] `emmie.png`
- [ ] `tita_lyn.png`
- [ ] `ate_christine.png`
- [ ] `lolo_shan.png`
- [ ] `glai.png`
- [ ] `kuya_ron.png`
- [ ] `tito_aaron.png`
- [ ] `kuya_kev.png`

## Padre, vendors, celebrities, local artists  (`art/npcs/`, 64x64, same folder)

- [ ] `padre_theo.png`
- [ ] `aling_tina.png`
- [ ] `mang_jun_jun.png`
- [ ] `tita_jo.png`
- [ ] `ate_maya.png`
- [ ] `kuya_jan_jan.png`
- [ ] `veh_iba.png`
- [ ] `heaven_christmas.png`
- [ ] `frank_dagat.png`
- [ ] `boys_at_the_bar.png`
- [ ] `olivia_rodriguez.png`

## Item icons  (`art/items/`, 32x32)

- [ ] `balloon_arch.png`
- [ ] `bicol_express.png`
- [ ] `buko_pandan.png`
- [ ] `buttered_chicken.png`
- [ ] `buttered_shrimp.png`
- [ ] `caldereta.png`
- [ ] `candelabras.png`
- [ ] `canopy_tent.png`
- [ ] `carbonara.png`
- [ ] `celebrity.png`
- [ ] `cloth_banderitas.png`
- [ ] `dinuguan.png`
- [ ] `estofado.png`
- [ ] `fresh_flowers_sampaguita_garlands.png`
- [ ] `fresh_lumpia.png`
- [ ] `fruit_salad.png`
- [ ] `ice_cream.png`
- [ ] `kansi.png`
- [ ] `karaoke.png`
- [ ] `leche_flan.png`
- [ ] `lechon.png`
- [ ] `local_artist.png`
- [ ] `macaroni_salad.png`
- [ ] `mango_graham.png`
- [ ] `oysters.png`
- [ ] `pabitin_materials.png`
- [ ] `pancit_bihon.png`
- [ ] `paper_banderitas.png`
- [ ] `plastic_chair_table_set.png`
- [ ] `plastic_flowers.png`
- [ ] `pork_adobo.png`
- [ ] `pork_barbeque.png`
- [ ] `pork_lumpia.png`
- [ ] `puto.png`
- [ ] `sisig.png`
- [ ] `spaghetti.png`
- [ ] `string_and_stage_lights.png`
- [ ] `valenciana.png`
- [ ] `wax_candles.png`
- [ ] `wooden_chair_table_set.png`
