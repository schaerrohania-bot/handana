package com.handana.ui.scene;

import com.handana.actions.InviteGuestAction;
import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.exceptions.GameException;
import com.handana.model.npcs.NonLocal;
import com.handana.ui.layout.PlaceLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * The phone: a vertical list of relatives and friends, a few per page. Inviting sends the same
 * general invite message to everyone; the reply is that person's own greeting.
 */
@Author(name = "TBD", date = "2026-12-05")
public final class PhoneModel {

    /** One row of the list. */
    public record Entry(NonLocal guest, boolean invited) {}

    /** The invite message you sent and what they answered. */
    public record Conversation(String sent, String reply) {}

    private final GameContext ctx;
    private final List<NonLocal> guests;
    private int page;

    public PhoneModel(GameContext ctx) {
        this.ctx = ctx;
        this.guests = ctx.getData().getNonLocals();
    }

    public int getPage() {
        return page;
    }

    public int pageCount() {
        return (guests.size() + PlaceLayout.PHONE_ROWS - 1) / PlaceLayout.PHONE_ROWS;
    }

    public void nextPage() {
        page = Math.min(page + 1, pageCount() - 1);
    }

    public void previousPage() {
        page = Math.max(page - 1, 0);
    }

    /** The rows on the current page. */
    public List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        int from = page * PlaceLayout.PHONE_ROWS;
        int to = Math.min(from + PlaceLayout.PHONE_ROWS, guests.size());
        for (int i = from; i < to; i++) {
            NonLocal g = guests.get(i);
            out.add(new Entry(g, ctx.getPlan().getInvitedGuests().contains(g)));
        }
        return out;
    }

    /** Invites the guest and returns the conversation to show. */
    public Conversation invite(NonLocal guest) {
        String sent = ctx.getData().getDialogue().getPhoneInvite();
        InviteGuestAction action = new InviteGuestAction(guest);
        if (!action.canDo(ctx)) {
            return new Conversation(sent, guest.getName() + " is already invited.");
        }
        try {
            action.perform(ctx);
            return new Conversation(sent, guest.getGreeting());
        } catch (GameException e) {
            return new Conversation(sent, GameMessages.of(e));
        }
    }
}
