package com.handana.engine.core;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;
import com.handana.model.items.Item;
import com.handana.model.npcs.NPC;

import java.util.List;
import java.util.Optional;

/**
 * Picks who asks for a favor and what they want from a shop that is open right now (a small fetch
 * quest).
 */
@Author(name = "TBD", date = "2026-12-01")
public class FavorGenerator {
    /**
     * {@code mandatory} favors (People Pleaser) cost -3 each if the day ends without doing them.
     */
    public record FavorRequest(NPC requester, Item requestedItem, boolean mandatory) {}

    /** Picks who asks and what they want, or nothing if no one or no shop is available. */
    public Optional<FavorRequest> generate(
            List<? extends NPC> availableNpcs,
            List<? extends Item> openShopItems,
            Roller roller,
            boolean mandatory) {
        if (availableNpcs.isEmpty() || openShopItems.isEmpty()) return Optional.empty();
        NPC npc = availableNpcs.get(roller.roll(availableNpcs.size()) - 1);
        Item item = openShopItems.get(roller.roll(openShopItems.size()) - 1);
        return Optional.of(new FavorRequest(npc, item, mandatory));
    }
}
