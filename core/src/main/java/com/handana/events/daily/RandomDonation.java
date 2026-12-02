package com.handana.events.daily;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.DailyEvent;

/** Someone donates AP: a d20 roll times 3. */
@Author(name = "TBD", date = "2026-12-01")
public class RandomDonation extends DailyEvent {
    private final int diceSides;
    private final int apMultiplier;

    public RandomDonation(int diceSides, int apMultiplier) {
        super("RandomDonation", "Random Donation");
        this.diceSides = diceSides;
        this.apMultiplier = apMultiplier;
    }

    @Override
    public void apply(GameContext context) {
        int bonus =
                (int)
                        Math.round(
                                context.getEventRoller().roll(diceSides)
                                        * apMultiplier
                                        * context.getEventScale());
        context.getPlayer().grantAp(bonus);
    }

    @Override
    public boolean isGood() {
        return true;
    }
}
