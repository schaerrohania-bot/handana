package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.FavorGenerator.FavorRequest;
import com.handana.engine.core.GameContext;

/**
 * Does today's favor. Costs the AP of the requested item; a small story bonus unless you are the
 * People Pleaser.
 */
@Author(name = "TBD", date = "2026-12-01")
public class FavorAction extends CommandAction {
    private final FavorRequest request;

    public FavorAction(FavorRequest request) {
        this.request = request;
    }

    /** Only for today's pending favor. */
    @Override
    public boolean canDo(GameContext context) {
        return request != null && context.getPendingFavor().map(p -> p == request).orElse(false);
    }

    /** The price of the item being fetched. */
    @Override
    public int apCost(GameContext context) {
        return context.getPriceCalculator().calculate(request.requestedItem().getBaseCost());
    }

    /** Completes the favor and gives the story bonus (not for People Pleaser). */
    @Override
    public String execute(GameContext context) {
        context.clearPendingFavor();
        if (!context.getPlayer().getArchetype().hasDailyFavor()) context.addStoryPoints(1);
        return "Did a favor for " + request.requester().getName();
    }
}
