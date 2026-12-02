package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.engine.time.Phase;
import com.handana.exceptions.GameException;
import com.handana.exceptions.PlaceClosedException;
import com.handana.model.places.Place;

/** Moves to a neighbouring place on the town map. Free, but closed places refuse you. */
@Author(name = "TBD", date = "2026-12-01")
public class MoveAction extends CommandAction {
    private final Place destination;

    public MoveAction(Place destination) {
        this.destination = destination;
    }

    /** Only to a place right next to the current one. */
    @Override
    public boolean canDo(GameContext context) {
        return destination != null && context.getCurrentPlace().isAdjacentTo(destination);
    }

    @Override
    public int apCost(GameContext context) {
        return 0;
    }

    /** Refuses if the destination is closed right now. */
    @Override
    protected void validate(GameContext context) throws GameException {
        Phase phase = context.getScheduler().getCurrentPhase(context.getPlayer());
        if (!destination.isAvailable(phase)) {
            throw new PlaceClosedException(destination.getName(), destination.getOpeningPhase());
        }
    }

    /** Moves the player. */
    @Override
    public String execute(GameContext context) {
        context.setCurrentPlace(destination);
        return "Moved to " + destination.getName();
    }
}
