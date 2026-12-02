package com.handana.events.daily;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.DailyEvent;

/** Everything costs more AP today. */
@Author(name = "TBD", date = "2026-12-01")
public class PriceHike extends DailyEvent {
    private final double multiplier;

    public PriceHike(double multiplier) {
        super("PriceHike", "Price Hike");
        this.multiplier = multiplier;
    }

    @Override
    public void apply(GameContext context) {
        double scaled = 1.0 + (multiplier - 1.0) * context.getEventScale();
        context.getPriceCalculator().addDaily(new com.handana.engine.pricing.PriceHike(scaled));
    }

    @Override
    public boolean isGood() {
        return false;
    }
}
