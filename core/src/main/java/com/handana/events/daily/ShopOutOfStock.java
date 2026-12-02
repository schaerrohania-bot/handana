package com.handana.events.daily;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.DailyEvent;
import com.handana.model.places.Shop;

import java.util.List;

/** One random shop is closed for the day. */
@Author(name = "TBD", date = "2026-12-01")
public class ShopOutOfStock extends DailyEvent {
    public ShopOutOfStock() {
        super("ShopOutOfStock", "Shop Out of Stock");
    }

    @Override
    public void apply(GameContext context) {
        List<Shop> shops = context.getWorld().getShops();
        Shop pick = shops.get(context.getEventRoller().roll(shops.size()) - 1);
        pick.setClosedForDay(true);
    }

    @Override
    public boolean isGood() {
        return false;
    }
}
