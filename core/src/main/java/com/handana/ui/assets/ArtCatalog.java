package com.handana.ui.assets;

import com.handana.annotations.Author;
import com.handana.archetypes.Archetype;
import com.handana.endings.EndingId;
import com.handana.model.items.Item;
import com.handana.model.npcs.NPC;
import com.handana.model.places.Place;
import com.handana.util.Slug;

import java.util.Locale;

/**
 * Where every picture lives. Art is found by NAME, not by code: drop a PNG with the right name into
 * assets/art/... and the game uses it; until then a placeholder is drawn. See assets/art/README.md.
 * No libGDX in here, so the naming rules are unit-testable.
 */
@Author(name = "TBD", date = "2026-12-01")
public final class ArtCatalog {
    public static final String TITLE_BACKGROUND = "art/ui/title_background.png";
    public static final String TITLE_LOGO = "art/ui/title_logo.png";
    public static final String PIXEL_FONT = "art/fonts/pixel.fnt";

    /** Stretchable frames (9-patch). Cut from the Sprout Lands UI pack, see art/CREDITS.md. */
    public static final String UI_WINDOW = "art/ui/window.png";

    public static final String UI_BUTTON = "art/ui/button.png";
    public static final String UI_BUTTON_HOVER = "art/ui/button_hover.png";
    public static final String UI_BUTTON_PRESSED = "art/ui/button_pressed.png";
    public static final String UI_SLOT = "art/ui/slot.png";

    private ArtCatalog() {}

    /** One background per place (the three tints are drawn on top in code). */
    public static String place(Place place) {
        return "art/places/" + place.getId() + ".png";
    }

    public static String npcPortrait(NPC npc) {
        return "art/npcs/" + npc.getId() + ".png";
    }

    /** Icon for something named in a like/dislike list ("Puto", "Karaoke", "Local Artist"...). */
    public static String itemByName(String name) {
        return "art/items/" + Slug.of(name) + ".png";
    }

    public static String item(Item item) {
        return "art/items/" + item.getId() + ".png";
    }

    public static String archetype(Archetype a) {
        return "art/archetypes/" + a.getKey().toLowerCase(Locale.ROOT) + ".png";
    }

    /** Story panels are numbered in the order they are shown, starting at 1. */
    public static String storyPanel(int number) {
        return "art/story/panel_" + number + ".png";
    }

    public static String ending(EndingId id) {
        return "art/endings/" + id.name().toLowerCase(Locale.ROOT) + ".png";
    }
}
