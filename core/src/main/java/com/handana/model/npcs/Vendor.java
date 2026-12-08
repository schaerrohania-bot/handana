package com.handana.model.npcs;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.model.places.Place;

import java.util.EnumSet;

/**
 * A shopkeeper. Availability follows the shop they work in, so a vendor is always "present" here.
 */
@Author(name = "TBD", date = "2026-12-01")
public class Vendor extends NPC {
    public enum Shop {
        PUBLIC_MARKET,
        GROCERY,
        DECO_STORE_1,
        DECO_STORE_2,
        OUTSOURCED
    }

    private final Shop shop;

    public Vendor(String name, String greeting, Shop shop) {
        super(name, AgeGroup.ADULT, EnumSet.allOf(Phase.class), greeting, PreferenceProfile.NONE);
        this.shop = shop;
    }

    public Shop getShop() {
        return shop;
    }

    /** A vendor is at their own shop. The outsourced caterer (Tita Jo) is reached by phone. */
    @Override
    public boolean isFoundAt(Place place) {
        if (shop == Shop.OUTSOURCED) {
            return true;
        }
        return place instanceof com.handana.model.places.Shop here && here.getVendor() == this;
    }
}
