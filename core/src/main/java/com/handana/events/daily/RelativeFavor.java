package com.handana.events.daily;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.DailyEvent;

/** A relative asks for a favor. Helping gives a small story bonus (not for the People Pleaser). */
@Author(name = "TBD", date = "2026-12-01")
public class RelativeFavor extends DailyEvent {
    public RelativeFavor() {
        super("RelativeFavor", "Relative Asks for a Favor");
    }

    @Override
    public void apply(GameContext context) {
        context.offerFavor(false);
    }

    @Override
    public boolean isGood() {
        return true;
    }
}
