package com.handana.events.daily;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.DailyEvent;

@Author(name = "TBD", date = "2026-12-01")
public class TalentCancels extends DailyEvent {
    public TalentCancels() { super("TalentCancels", "Talent Cancels"); }

    @Override
    public void apply(GameContext context) {
        if (!context.getPlan().getTalents().isEmpty() && context.passesEventScale()) {
            context.getPlan().removeTalent(context.getPlan().getTalents().get(0));
        }
    }

    @Override public boolean isGood() { return false; }
}
