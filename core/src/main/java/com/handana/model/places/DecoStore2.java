package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.model.npcs.Vendor;

import java.util.Set;

/** Pricier decorations that last longer. Open morning and noon. */
@Author(name = "TBD", date = "2026-12-01")
public class DecoStore2 extends Shop {
    public DecoStore2(Vendor vendor) {
        super("Deco Store 2", Set.of(Phase.MORNING, Phase.NOON), vendor, "D2");
    }
}
