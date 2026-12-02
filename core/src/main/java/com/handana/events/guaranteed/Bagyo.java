package com.handana.events.guaranteed;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.GuaranteedEvent;
import com.handana.model.items.Decoration;

import java.util.ArrayList;
import java.util.List;

/**
 * Typhoon. Rainy all day; the damage lands at the END of the day: decorations roll to break (unless
 * the player owns the Canopy Tent), fresh flowers are lost, the next day starts with cleanup, and
 * the public market closes for good.
 */
@Author(name = "TBD", date = "2026-12-01")
public class Bagyo extends GuaranteedEvent {
    public static final int CLEANUP_AP = 20;
    private static final String CANOPY = "Canopy Tent";
    private static final String FRESH_FLOWERS = "Fresh Flowers & Sampaguita Garlands";

    public Bagyo() {
        super("Bagyo", "Bagyo");
    }

    @Override
    public void apply(GameContext context) {
        boolean hasCanopy = context.getPlan().hasKind(CANOPY);
        List<Decoration> lost = new ArrayList<>();
        for (Decoration d : context.getPlan().getDecorations()) {
            if (d.getName().equalsIgnoreCase(FRESH_FLOWERS)) {
                lost.add(d);
            } else if (!hasCanopy && d.rollBagyoBreak(context.getEventRoller())) {
                lost.add(d);
            }
        }
        lost.forEach(context.getPlan()::removeDecoration);
        context.getScheduler().queueApPenalty(CLEANUP_AP);
        context.getWorld().getPublicMarket().setClosedPermanently(true);
    }

    @Override
    public Timing getTiming() {
        return Timing.END_OF_DAY;
    }

    @Override
    public boolean isGood() {
        return false;
    }
}
