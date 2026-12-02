package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.model.npcs.Vendor;

import java.util.List;

/**
 * The town and how its panels connect (design doc, page 1):
 *
 * <pre>
 *            Church
 *              |
 *   House -- Plaza -- Grocery -- Public Market
 *              |
 *         Deco Store 1
 *              |
 *         Deco Store 2
 * </pre>
 */
@Author(name = "TBD", date = "2026-12-01")
public class WorldMap {
    private final Home home = new Home();
    private final Plaza plaza = new Plaza();
    private final Church church = new Church();
    private final GroceryStore grocery;
    private final PublicMarket market;
    private final DecoStore1 deco1;
    private final DecoStore2 deco2;

    public WorldMap(List<Vendor> vendors) {
        grocery = new GroceryStore(find(vendors, Vendor.Shop.GROCERY));
        market = new PublicMarket(find(vendors, Vendor.Shop.PUBLIC_MARKET));
        deco1 = new DecoStore1(find(vendors, Vendor.Shop.DECO_STORE_1));
        deco2 = new DecoStore2(find(vendors, Vendor.Shop.DECO_STORE_2));

        plaza.connect(Direction.LEFT, home);
        plaza.connect(Direction.UP, church);
        plaza.connect(Direction.RIGHT, grocery);
        grocery.connect(Direction.RIGHT, market);
        plaza.connect(Direction.DOWN, deco1);
        deco1.connect(Direction.DOWN, deco2);
    }

    private static Vendor find(List<Vendor> vendors, Vendor.Shop shop) {
        return vendors.stream().filter(v -> v.getShop() == shop).findFirst().orElse(null);
    }

    public Home getHome() {
        return home;
    }

    public Plaza getPlaza() {
        return plaza;
    }

    public Church getChurch() {
        return church;
    }

    public GroceryStore getGrocery() {
        return grocery;
    }

    public PublicMarket getPublicMarket() {
        return market;
    }

    public DecoStore1 getDecoStore1() {
        return deco1;
    }

    public DecoStore2 getDecoStore2() {
        return deco2;
    }

    public List<Place> getAllPlaces() {
        return List.of(home, plaza, church, grocery, market, deco1, deco2);
    }

    public List<Shop> getShops() {
        return List.of(grocery, market, deco1, deco2);
    }

    /** Called when a new day begins. */
    public void startNewDay() {
        getAllPlaces().forEach(Place::startNewDay);
    }
}
