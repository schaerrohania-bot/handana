package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.engine.time.Phase;
import com.handana.exceptions.GameException;
import com.handana.exceptions.PlaceClosedException;
import com.handana.model.items.Decoration;
import com.handana.model.items.Dish;
import com.handana.model.items.Item;
import com.handana.model.places.Shop;
import com.handana.model.plan.Headcount;
import com.handana.model.plan.QualityStar;
import com.handana.model.plan.Tray;

/** Buys one tray or one decoration lot from the shop the player is standing in. */
@Author(name = "TBD", date = "2026-12-01")
public class BuyAction extends CommandAction {
    private final Item item;

    public BuyAction(Item item) {
        this.item = item;
    }

    private static Shop shopOf(GameContext context) {
        return context.getCurrentPlace() instanceof Shop s ? s : null;
    }

    /** Only works inside the shop that sells this item. */
    @Override
    public boolean canDo(GameContext context) {
        Shop shop = shopOf(context);
        return item != null
                && shop != null
                && shop.getSourceCode().equals(item.getSource())
                && (item instanceof Dish || item instanceof Decoration);
    }

    /** Price after archetype and event changes. */
    @Override
    public int apCost(GameContext context) {
        return context.getPriceCalculator().calculate(item.getBaseCost());
    }

    /** Refuses if the shop is closed right now (before any AP is spent). */
    @Override
    protected void validate(GameContext context) throws GameException {
        Shop shop = shopOf(context);
        Phase phase = context.getScheduler().getCurrentPhase(context.getPlayer());
        if (!shop.isAvailable(phase))
            throw new PlaceClosedException(shop.getName(), shop.getOpeningPhase());
    }

    /** Adds the tray or decoration to the plan. */
    @Override
    public String execute(GameContext context) {
        String warning = "";
        if (item instanceof Dish dish) {
            boolean morning =
                    context.getScheduler().getCurrentPhase(context.getPlayer()) == Phase.MORNING;
            QualityStar star =
                    context.getStarTable().rollStar(dish.getSource(), morning, context.getRoller());
            context.getPlan().addTray(new Tray(dish, star, context.getPlayer().getCurrentDay()));
            if (context.getPlan().totalPortions() > Headcount.MAX_POSSIBLE)
                warning = " (warning: more food than the plaza could ever need)";
        } else if (item instanceof Decoration deco) {
            context.getPlan().addDecoration(deco);
            if (context.getPlan().totalSeats() > Headcount.MAX_POSSIBLE)
                warning = " (warning: more seats than the plaza could ever need)";
        }
        return "Bought " + item.getName() + warning;
    }
}
