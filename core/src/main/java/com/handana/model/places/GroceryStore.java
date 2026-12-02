package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.model.npcs.Vendor;

import java.util.Set;

/** Cheap, low quality food. Open all day. */
@Author(name = "TBD", date = "2026-12-01")
public class GroceryStore extends Shop {
    public GroceryStore(Vendor vendor) {
        super("Grocery Store", Set.of(Phase.MORNING, Phase.NOON, Phase.NIGHT), vendor, "GS");
    }
}
