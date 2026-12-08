package com.handana.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.model.places.Direction;
import com.handana.ui.layout.PlaceLayout;
import com.handana.ui.layout.Rect;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/** The layout rules: nothing leaves the 800x600 screen and nothing shown together overlaps. */
class PlaceLayoutTest {
    private final Rect screen = PlaceLayout.screen();

    private List<Rect> arrows() {
        List<Rect> out = new ArrayList<>();
        for (Direction d : Direction.values()) {
            out.add(PlaceLayout.arrow(d));
        }
        return out;
    }

    private void assertNoOverlap(List<Rect> rects, String what) {
        for (int i = 0; i < rects.size(); i++) {
            for (int j = i + 1; j < rects.size(); j++) {
                assertFalse(rects.get(i).overlaps(rects.get(j)), what + " " + i + " and " + j);
            }
        }
    }

    @Test
    void theScreenIsFourByThree() {
        assertTrue(screen.w() / screen.h() > 1.33 && screen.w() / screen.h() < 1.34);
    }

    @Test
    void everythingStaysOnTheScreen() {
        List<Rect> all = new ArrayList<>(arrows());
        all.addAll(
                List.of(
                        PlaceLayout.hudBar(),
                        PlaceLayout.phoneButton(),
                        PlaceLayout.messageLine(),
                        PlaceLayout.goButton(),
                        PlaceLayout.sleepButton(),
                        PlaceLayout.singleNpcSpot(),
                        PlaceLayout.vendorSpot(),
                        PlaceLayout.dialogWindow(),
                        PlaceLayout.phonePanel()));
        for (int i = 0; i < PlaceLayout.NPC_SLOTS; i++) all.add(PlaceLayout.npcSlot(i));
        for (int i = 0; i < PlaceLayout.ITEMS_PER_SHOP; i++) {
            all.add(PlaceLayout.itemFrame(i));
            all.add(PlaceLayout.itemSprite(i));
            all.add(PlaceLayout.buyButton(i));
        }
        for (int i = 0; i < PlaceLayout.PHONE_ROWS; i++) {
            all.add(PlaceLayout.phoneRow(i));
            all.add(PlaceLayout.phoneInviteButton(i));
        }
        for (Rect r : all) {
            assertTrue(r.isInside(screen), "off screen: " + r);
        }
    }

    @Test
    void thereIsRoomForAllTwentyLocalsOnThePlazaWithoutOverlap() {
        List<Rect> slots = new ArrayList<>();
        for (int i = 0; i < PlaceLayout.NPC_SLOTS; i++) slots.add(PlaceLayout.npcSlot(i));
        assertNoOverlap(slots, "npc slot");
        assertTrue(PlaceLayout.NPC_SLOTS >= 20);
    }

    @Test
    void shopItemFramesDoNotOverlapEachOtherOrTheVendor() {
        List<Rect> frames = new ArrayList<>();
        for (int i = 0; i < PlaceLayout.ITEMS_PER_SHOP; i++) frames.add(PlaceLayout.itemFrame(i));
        assertNoOverlap(frames, "item frame");
        for (Rect f : frames) assertFalse(f.overlaps(PlaceLayout.vendorSpot()));
    }

    @Test
    void theBuyButtonAndSpriteSitInsideTheirFrame() {
        for (int i = 0; i < PlaceLayout.ITEMS_PER_SHOP; i++) {
            assertTrue(PlaceLayout.buyButton(i).isInside(PlaceLayout.itemFrame(i)));
            assertTrue(PlaceLayout.itemSprite(i).isInside(PlaceLayout.itemFrame(i)));
            assertFalse(PlaceLayout.buyButton(i).overlaps(PlaceLayout.itemSprite(i)));
        }
    }

    @Test
    void navigationArrowsNeverCoverAnythingYouCanClick() {
        List<Rect> clickable = new ArrayList<>();
        for (int i = 0; i < PlaceLayout.NPC_SLOTS; i++) clickable.add(PlaceLayout.npcSlot(i));
        for (int i = 0; i < PlaceLayout.ITEMS_PER_SHOP; i++)
            clickable.add(PlaceLayout.itemFrame(i));
        clickable.addAll(
                List.of(
                        PlaceLayout.singleNpcSpot(), PlaceLayout.vendorSpot(),
                        PlaceLayout.sleepButton(), PlaceLayout.phoneButton()));
        for (Rect arrow : arrows()) {
            for (Rect c : clickable) assertFalse(arrow.overlaps(c), arrow + " covers " + c);
            assertFalse(arrow.overlaps(PlaceLayout.hudBar()));
            assertFalse(arrow.overlaps(PlaceLayout.messageLine()));
        }
        assertNoOverlap(arrows(), "arrow");
        assertFalse(PlaceLayout.goButton().overlaps(PlaceLayout.arrow(Direction.DOWN)));
    }

    @Test
    void dialogOptionsAndPreferenceSpritesFitInsideTheWindow() {
        Rect window = PlaceLayout.dialogWindow();
        List<Rect> options = new ArrayList<>();
        for (int i = 0; i < PlaceLayout.MAX_DIALOG_OPTIONS; i++)
            options.add(PlaceLayout.dialogOption(i));
        for (Rect r : options) assertTrue(r.isInside(window));
        assertNoOverlap(options, "dialog option");
        for (int i = 0; i < PlaceLayout.MAX_PREFERENCE_SPRITES; i++) {
            assertTrue(PlaceLayout.likeSprite(i).isInside(window));
            assertTrue(PlaceLayout.dislikeSprite(i).isInside(window));
            assertFalse(PlaceLayout.likeSprite(i).overlaps(PlaceLayout.dislikeSprite(i)));
            for (Rect o : options) assertFalse(PlaceLayout.dislikeSprite(i).overlaps(o));
        }
        assertTrue(PlaceLayout.dialogPortrait().isInside(window));
        assertFalse(PlaceLayout.dialogPortrait().overlaps(PlaceLayout.likeSprite(0)));
    }

    @Test
    void phoneRowsPagerAndConversationDoNotOverlap() {
        List<Rect> rows = new ArrayList<>();
        for (int i = 0; i < PlaceLayout.PHONE_ROWS; i++) rows.add(PlaceLayout.phoneRow(i));
        assertNoOverlap(rows, "phone row");
        for (int i = 0; i < PlaceLayout.PHONE_ROWS; i++) {
            assertTrue(PlaceLayout.phoneInviteButton(i).isInside(PlaceLayout.phoneRow(i)));
        }
        Rect panel = PlaceLayout.phonePanel();
        for (Rect r :
                List.of(
                        PlaceLayout.phonePrev(),
                        PlaceLayout.phoneNext(),
                        PlaceLayout.phoneClose(),
                        PlaceLayout.phoneConversation())) {
            assertTrue(r.isInside(panel));
            for (Rect row : rows) assertFalse(r.overlaps(row), r + " overlaps a row");
        }
        assertFalse(PlaceLayout.phonePrev().overlaps(PlaceLayout.phoneNext()));
    }

    @Test
    void rectHitTestingWorks() {
        Rect r = new Rect(10, 10, 20, 20);
        assertTrue(r.contains(10, 10));
        assertTrue(r.contains(30, 30));
        assertTrue(r.contains(20, 20));
        assertFalse(r.contains(9, 20));
        assertFalse(r.contains(20, 31));
    }

    @Test
    void askingForAMissingSlotFails() {
        assertThrows(IllegalArgumentException.class, () -> PlaceLayout.npcSlot(21));
        assertThrows(IllegalArgumentException.class, () -> PlaceLayout.itemFrame(12));
        assertThrows(IllegalArgumentException.class, () -> PlaceLayout.dialogOption(3));
    }
}
