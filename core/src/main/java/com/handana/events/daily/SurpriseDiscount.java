package com.handana.events.daily;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.DailyEvent;

/** Everything costs less AP today. */
@Author(name = "TBD", date = "2026-12-01")
public class SurpriseDiscount extends DailyEvent {
    private final double multiplier;

    public SurpriseDiscount(double multiplier) {
        super("SurpriseDiscount", "Surprise Discount");
        this.multiplier = multiplier;
    }

    @Override
    public void apply(GameContext context) {
        double scaled = Math.max(0.1, 1.0 - (1.0 - multiplier) * context.getEventScale());
        context.getPriceCalculator()
                .addDaily(new com.handana.engine.pricing.SurpriseDiscount(scaled));
    }

    @Override
    public boolean isGood() {
        return true;
    }
}
