package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.engine.time.Phase;
import com.handana.exceptions.GameException;
import com.handana.exceptions.NpcUnavailableException;
import com.handana.model.npcs.NonLocal;

/** Invites a relative or friend by phone. Free; adds +1 to the headcount (up to 25). */
@Author(name = "TBD", date = "2026-12-01")
public class InviteGuestAction extends CommandAction {
    private final NonLocal guest;

    public InviteGuestAction(NonLocal guest) { this.guest = guest; }

    @Override
    public boolean canDo(GameContext context) {
        return guest != null && !context.getPlan().getInvitedGuests().contains(guest);
    }

    @Override public int apCost(GameContext context) { return 0; }

    @Override
    protected void validate(GameContext context) throws GameException {
        Phase phase = context.getScheduler().getCurrentPhase(context.getPlayer());
        if (!guest.isAvailable(phase)) throw new NpcUnavailableException(guest.getName(), guest.getNextAvailablePhase());
    }

    @Override
    public String execute(GameContext context) {
        context.getPlan().inviteGuest(guest);
        return "Invited " + guest.getName();
    }
}
