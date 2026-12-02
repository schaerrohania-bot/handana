package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.model.npcs.Vendor;

import java.util.Set;

/** Cheap decorations that break easily. Open all day. */
@Author(name = "TBD", date = "2026-12-01")
public class DecoStore1 extends Shop {
    public DecoStore1(Vendor vendor) {
        super("Deco Store 1", Set.of(Phase.MORNING, Phase.NOON, Phase.NIGHT), vendor, "D1");
    }
}
