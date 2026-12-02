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

    public InviteGuestAction(NonLocal guest) {
        this.guest = guest;
    }

    /** Only for someone not already invited. */
    @Override
    public boolean canDo(GameContext context) {
        return guest != null && !context.getPlan().getInvitedGuests().contains(guest);
    }

    @Override
    public int apCost(GameContext context) {
        return 0;
    }

    /** Refuses if the guest cannot be reached right now. */
    @Override
    protected void validate(GameContext context) throws GameException {
        Phase phase = context.getScheduler().getCurrentPhase(context.getPlayer());
        if (!guest.isAvailable(phase))
            throw new NpcUnavailableException(guest.getName(), guest.getNextAvailablePhase());
    }

    /** Adds the guest to the headcount. */
    @Override
    public String execute(GameContext context) {
        context.getPlan().inviteGuest(guest);
        return "Invited " + guest.getName();
    }
}
