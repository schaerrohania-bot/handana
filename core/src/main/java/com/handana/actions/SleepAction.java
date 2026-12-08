package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;

/** Ends the day early. Unused AP is lost. The engine moves to the next day. */
@Author(name = "TBD", date = "2026-12-01")
public class SleepAction extends CommandAction {
    /** Sleeping only happens at Home. */
    @Override
    public boolean canDo(GameContext context) {
        return context.getCurrentPlace() instanceof com.handana.model.places.Home;
    }

    @Override
    public int apCost(GameContext context) {
        return 0;
    }

    /** Ends the day. Unused AP is lost. */
    @Override
    public String execute(GameContext context) {
        context.setSleepRequested(true);
        return "Went to sleep";
    }
}
