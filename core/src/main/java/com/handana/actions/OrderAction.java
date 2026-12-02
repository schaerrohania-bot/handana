package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.model.items.Dish;
import com.handana.model.plan.QualityStar;
import com.handana.model.plan.Tray;

/** Orders an outsourced dish by phone. It arrives two days later. */
@Author(name = "TBD", date = "2026-12-01")
public class OrderAction extends CommandAction {
    public static final int DELIVERY_DAYS = 2;
    private final Dish dish;

    public OrderAction(Dish dish) {
        this.dish = dish;
    }

    @Override
    public boolean canDo(GameContext context) {
        return dish != null && "OS".equals(dish.getSource());
    }

    @Override
    public int apCost(GameContext context) {
        return context.getPriceCalculator().calculate(dish.getBaseCost());
    }

    /** Rolls the quality and queues the tray to arrive in 2 days. */
    @Override
    public String execute(GameContext context) {
        QualityStar star = context.getStarTable().rollStar("OS", false, context.getRoller());
        int arrivalDay = context.getPlayer().getCurrentDay() + DELIVERY_DAYS;
        context.getDeliveryQueue().enqueue(new Tray(dish, star, arrivalDay));
        int fiestaDay = context.getPlayer().getArchetype().getTotalDays() + 1;
        String warning =
                arrivalDay > fiestaDay ? " (warning: this will arrive after the fiesta)" : "";
        return "Ordered " + dish.getName() + " (arrives Day " + arrivalDay + ")" + warning;
    }
}
