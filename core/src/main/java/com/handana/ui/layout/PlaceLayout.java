package com.handana.ui.layout;

import com.handana.annotations.Author;
import com.handana.model.places.Direction;

/**
 * Where everything goes on the 800x600 screen. Plain numbers, no libGDX, so the layout can be
 * tested: nothing leaves the screen and nothing that is shown together overlaps.
 */
@Author(name = "TBD", date = "2026-12-05")
public final class PlaceLayout {
    public static final int NPC_SLOTS = 21;
    public static final int ITEMS_PER_SHOP = 12;
    public static final int PHONE_ROWS = 7;
    public static final int MAX_PREFERENCE_SPRITES = 12;
    public static final int MAX_DIALOG_OPTIONS = 3;

    private PlaceLayout() {}

    public static Rect screen() {
        return new Rect(0, 0, ScreenSpec.WIDTH, ScreenSpec.HEIGHT);
    }

    // ---- always on screen -------------------------------------------------------------------
    public static Rect hudBar() {
        return new Rect(0, 560, 800, 40);
    }

    public static Rect phoneButton() {
        return new Rect(690, 564, 100, 32);
    }

    public static Rect messageLine() {
        return new Rect(0, 0, 800, 36);
    }

    /** Arrow buttons that flip to the neighbouring place panel. */
    public static Rect arrow(Direction d) {
        return switch (d) {
            case UP -> new Rect(360, 520, 80, 36);
            case DOWN -> new Rect(360, 40, 80, 36);
            case LEFT -> new Rect(8, 280, 44, 80);
            case RIGHT -> new Rect(748, 280, 44, 80);
        };
    }

    /** "Go there" button, shown while looking at a neighbouring place. */
    public static Rect goButton() {
        return new Rect(320, 90, 160, 44);
    }

    public static Rect sleepButton() {
        return new Rect(640, 90, 130, 44);
    }

    // ---- people -----------------------------------------------------------------------------
    /**
     * One of 21 fixed spots on the plaza (7 columns x 3 rows). Each local always uses the same
     * spot.
     */
    public static Rect npcSlot(int index) {
        if (index < 0 || index >= NPC_SLOTS) {
            throw new IllegalArgumentException("No NPC slot " + index);
        }
        int col = index % 7;
        int row = index / 7;
        return new Rect(70 + col * 100, 360 - row * 110, 70, 84);
    }

    /** The single person at Home (Mama) or at the Church (Padre Theo). */
    public static Rect singleNpcSpot() {
        return new Rect(340, 230, 90, 108);
    }

    /** The vendor stands on the right of a shop. */
    public static Rect vendorSpot() {
        return new Rect(610, 250, 130, 160);
    }

    // ---- shop items (4 columns x 3 rows, on the left of the shop) ----------------------------
    public static Rect itemFrame(int index) {
        if (index < 0 || index >= ITEMS_PER_SHOP) {
            throw new IllegalArgumentException("No item frame " + index);
        }
        return new Rect(70 + (index % 4) * 130, 370 - (index / 4) * 145, 120, 140);
    }

    public static Rect itemSprite(int index) {
        Rect f = itemFrame(index);
        return new Rect(f.x() + 36, f.top() - 62, 48, 48);
    }

    public static Rect buyButton(int index) {
        Rect f = itemFrame(index);
        return new Rect(f.x() + 15, f.y() + 8, 90, 30);
    }

    // ---- message window ---------------------------------------------------------------------
    public static Rect dialogWindow() {
        return new Rect(30, 20, 740, 300);
    }

    public static Rect dialogPortrait() {
        return new Rect(48, 220, 84, 90);
    }

    public static Rect dialogText() {
        return new Rect(150, 250, 600, 60);
    }

    public static Rect dialogOption(int index) {
        if (index < 0 || index >= MAX_DIALOG_OPTIONS) {
            throw new IllegalArgumentException("No dialog option " + index);
        }
        return new Rect(150 + index * 170, 36, 160, 40);
    }

    /** Food or decoration sprites the NPC likes. */
    public static Rect likeSprite(int index) {
        return new Rect(220 + index * 44, 192, 36, 36);
    }

    /** Food or decoration sprites the NPC dislikes. */
    public static Rect dislikeSprite(int index) {
        return new Rect(220 + index * 44, 146, 36, 36);
    }

    // ---- phone panel ------------------------------------------------------------------------
    public static Rect phonePanel() {
        return new Rect(100, 40, 600, 480);
    }

    public static Rect phoneRow(int index) {
        return new Rect(120, 440 - index * 42, 560, 38);
    }

    public static Rect phoneInviteButton(int index) {
        Rect r = phoneRow(index);
        return new Rect(580, r.y() + 3, 90, 32);
    }

    public static Rect phonePrev() {
        return new Rect(120, 145, 80, 32);
    }

    public static Rect phoneNext() {
        return new Rect(210, 145, 80, 32);
    }

    public static Rect phoneClose() {
        return new Rect(600, 485, 90, 28);
    }

    public static Rect phoneConversation() {
        return new Rect(120, 50, 560, 90);
    }
}
