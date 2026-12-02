package com.handana.events.daily;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.DailyEvent;

/** No night phase: the day ends once noon is over and leftover AP is lost. */
@Author(name = "TBD", date = "2026-12-01")
public class PowerOutage extends DailyEvent {
    public PowerOutage() {
        super("PowerOutage", "Power Outage");
    }

    @Override
    public void apply(GameContext context) {
        context.getScheduler().setForceEndAfterNoon(true);
    }

    @Override
    public boolean isGood() {
        return false;
    }
}
