package com.handana.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.archetypes.BaseGuy;
import com.handana.engine.core.GameContext;
import com.handana.engine.dice.FixedRoller;
import com.handana.model.player.Player;
import com.handana.ui.layout.PlaceLayout;
import com.handana.ui.scene.GameMessages;
import com.handana.ui.scene.PhoneModel;

import org.junit.jupiter.api.Test;

class PhoneModelTest {
    private GameContext newGame() {
        GameContext c = GameContext.create(TestData.get(), new Player("T", new BaseGuy()));
        c.useRoller(new FixedRoller(3));
        c.getScheduler().startDay(c.getPlayer(), new FixedRoller(3));
        return c;
    }

    @Test
    void theListIsPagedSevenAtATimeAndCoversAllTwentyFiveGuests() {
        PhoneModel phone = new PhoneModel(newGame());
        assertEquals(4, phone.pageCount());
        assertEquals(PlaceLayout.PHONE_ROWS, phone.entries().size());
        int seen = 0;
        for (int p = 0; p < phone.pageCount(); p++) {
            seen += phone.entries().size();
            phone.nextPage();
        }
        assertEquals(25, seen);
    }

    @Test
    void pagingStopsAtTheEnds() {
        PhoneModel phone = new PhoneModel(newGame());
        phone.previousPage();
        assertEquals(0, phone.getPage());
        for (int i = 0; i < 10; i++) phone.nextPage();
        assertEquals(3, phone.getPage());
        assertEquals(4, phone.entries().size(), "the last page has 25 - 21 = 4");
    }

    @Test
    void invitingSendsTheGeneralMessageAndGetsTheGuestsOwnReply() {
        GameContext c = newGame();
        PhoneModel phone = new PhoneModel(c);
        var guest = phone.entries().get(0).guest();
        PhoneModel.Conversation talk = phone.invite(guest);
        assertEquals(TestData.get().getDialogue().getPhoneInvite(), talk.sent());
        assertFalse(talk.sent().isEmpty());
        assertEquals(guest.getGreeting(), talk.reply());
        assertTrue(c.getPlan().getInvitedGuests().contains(guest));
        assertTrue(phone.entries().get(0).invited());
        assertEquals(0, c.getTotalApSpent(), "inviting is free");
    }

    @Test
    void invitingTwiceDoesNotDuplicate() {
        GameContext c = newGame();
        PhoneModel phone = new PhoneModel(c);
        var guest = phone.entries().get(0).guest();
        phone.invite(guest);
        PhoneModel.Conversation again = phone.invite(guest);
        assertTrue(again.reply().contains("already invited"));
        assertEquals(1, c.getPlan().getInvitedGuests().size());
    }

    @Test
    void ruleFailuresBecomeReadableMessages() {
        assertEquals(
                "Not enough AP. Missing: 4",
                GameMessages.of(new com.handana.exceptions.InsufficientApException(4)));
        assertTrue(
                GameMessages.of(
                                new com.handana.exceptions.PlaceClosedException(
                                        "Church", com.handana.engine.time.Phase.MORNING))
                        .contains("Opens in the morning"));
        assertTrue(
                GameMessages.of(
                                new com.handana.exceptions.NpcUnavailableException(
                                        "Mang Tomas", com.handana.engine.time.Phase.NOON))
                        .contains("Back in the noon"));
    }
}
