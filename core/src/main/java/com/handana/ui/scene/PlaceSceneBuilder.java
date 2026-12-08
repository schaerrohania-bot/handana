package com.handana.ui.scene;

import com.handana.actions.BuyAction;
import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.model.items.Item;
import com.handana.model.npcs.NPC;
import com.handana.model.npcs.Vendor;
import com.handana.model.places.Home;
import com.handana.model.places.Place;
import com.handana.model.places.Plaza;
import com.handana.model.places.Shop;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.layout.PlaceLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Works out what can be clicked in the place the player is standing in right now: the people who
 * are around at this time of day, a shop's vendor and items, or the sleep button at Home. Plain
 * Java, so it is unit tested without a window.
 */
@Author(name = "TBD", date = "2026-12-05")
public final class PlaceSceneBuilder {
    private PlaceSceneBuilder() {}

    public static List<Hotspot> build(GameContext ctx) {
        Place place = ctx.getCurrentPlace();
        List<Hotspot> out = new ArrayList<>();
        List<NPC> here = ctx.getNpcsHere();

        if (place instanceof Plaza) {
            // Each local always stands in the same spot; only those around right now appear.
            for (NPC npc : here) {
                int index = ctx.getData().getLocals().indexOf(npc);
                if (index >= 0 && index < PlaceLayout.NPC_SLOTS) {
                    out.add(person(npc, PlaceLayout.npcSlot(index)));
                }
            }
        } else if (place instanceof Shop shop) {
            for (NPC npc : here) {
                if (npc instanceof Vendor) {
                    out.add(person(npc, PlaceLayout.vendorSpot()));
                }
            }
            addItems(ctx, shop, out);
        } else if (!here.isEmpty()) {
            // Home (Mama) and the Church (Padre Theo) each have one person.
            out.add(person(here.get(0), PlaceLayout.singleNpcSpot()));
        }

        if (place instanceof Home) {
            out.add(
                    new Hotspot(
                            Hotspot.Kind.SLEEP,
                            PlaceLayout.sleepButton(),
                            "Sleep",
                            null,
                            null,
                            true,
                            0));
        }
        return out;
    }

    private static Hotspot person(NPC npc, com.handana.ui.layout.Rect rect) {
        return new Hotspot(
                Hotspot.Kind.NPC, rect, npc.getName(), ArtCatalog.npcPortrait(npc), npc, true, 0);
    }

    /** Item frames (with a price) and a Buy button under each. At most 12 fit on screen. */
    private static void addItems(GameContext ctx, Shop shop, List<Hotspot> out) {
        List<Item> items = ctx.getData().itemsSoldAt(shop.getSourceCode());
        for (int i = 0; i < items.size() && i < PlaceLayout.ITEMS_PER_SHOP; i++) {
            Item item = items.get(i);
            int cost = ctx.getPriceCalculator().calculate(item);
            boolean canBuy = new BuyAction(item).canDo(ctx) && ctx.getPlayer().getAp() >= cost;
            out.add(
                    new Hotspot(
                            Hotspot.Kind.ITEM,
                            PlaceLayout.itemFrame(i),
                            item.getName(),
                            ArtCatalog.item(item),
                            item,
                            canBuy,
                            cost));
            out.add(
                    new Hotspot(
                            Hotspot.Kind.BUY,
                            PlaceLayout.buyButton(i),
                            "Buy",
                            null,
                            item,
                            canBuy,
                            cost));
        }
    }
}
