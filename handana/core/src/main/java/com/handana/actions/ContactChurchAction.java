package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.engine.time.Phase;
import com.handana.exceptions.GameException;
import com.handana.exceptions.PlaceClosedException;
import com.handana.model.places.Church;

/** Arranges the procession with Padre Theo. Free, required, and only possible while the church is open. */
@Author(name = "TBD", date = "2026-12-01")
public class ContactChurchAction extends CommandAction {

    @Override
    public boolean canDo(GameContext context) {
        return !context.getPlan().isChurchContacted() && context.getCurrentPlace() instanceof Church;
    }

    @Override public int apCost(GameContext context) { return 0; }

    @Override
    protected void validate(GameContext context) throws GameException {
        Phase phase = context.getScheduler().getCurrentPhase(context.getPlayer());
        Church church = (Church) context.getCurrentPlace();
        if (!church.isAvailable(phase)) throw new PlaceClosedException(church.getName(), church.getOpeningPhase());
    }

    @Override
    public String execute(GameContext context) {
        context.getPlan().setChurchContacted(true);
        return "Arranged procession with Padre Theo";
    }
}
