package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.model.npcs.Vendor;

import java.util.Set;

/** Fresh, high quality food. Open morning and noon. */
@Author(name = "TBD", date = "2026-12-01")
public class PublicMarket extends Shop {
    public PublicMarket(Vendor vendor) {
        super("Public Market", Set.of(Phase.MORNING, Phase.NOON), vendor, "PB");
    }
}
