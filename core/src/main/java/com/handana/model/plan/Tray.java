package com.handana.model.plan;

import com.handana.annotations.Author;
import com.handana.model.items.Dish;

/** One tray of food with its quality star and the day it arrives. */
@Author(name = "TBD", date = "2026-12-01")
public class Tray {
    private final Dish dish;
    private QualityStar star;
    private final int deliveryDay;

    public Tray(Dish dish, QualityStar star, int deliveryDay) {
        this.dish = dish;
        this.star = star;
        this.deliveryDay = deliveryDay;
    }

    /** Guests this tray feeds: 5 normally, 10 for Lechon. */
    public int getCoverage() {
        return dish.getPortionsPerTray();
    }

    public Dish getDish() {
        return dish;
    }

    public QualityStar getStar() {
        return star;
    }

    /** Used by the Perfectionist's once-a-day tray reroll. */
    public void setStar(QualityStar star) {
        this.star = star;
    }

    public int getDeliveryDay() {
        return deliveryDay;
    }
}
