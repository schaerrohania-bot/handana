package com.handana.events.guaranteed;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.engine.pricing.ViralPostSurcharge;
import com.handana.events.base.GuaranteedEvent;

/**
 * +15 unnamed visitors, every price rises 30% for the rest of the game (shops AND performer fees,
 * because both go through the same PriceCalculator), and booked talent may cancel before the
 * fiesta.
 */
@Author(name = "TBD", date = "2026-12-01")
public class ViralPost extends GuaranteedEvent {
    private final int extraVisitors;
    private final double shopMultiplier;

    public ViralPost(int extraVisitors, double shopMultiplier) {
        super("ViralPost", "Viral Post");
        this.extraVisitors = extraVisitors;
        this.shopMultiplier = shopMultiplier;
    }

    @Override
    public void apply(GameContext context) {
        context.getPlan().addExtraCrowd(extraVisitors);
        context.getPriceCalculator().addLasting(new ViralPostSurcharge(shopMultiplier));
        context.setTalentCancelRisk(true);
    }

    @Override
    public boolean isGood() {
        return false;
    }
}
