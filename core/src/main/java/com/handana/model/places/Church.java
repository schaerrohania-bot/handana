package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;

import java.util.Set;

/** Where the player contacts Padre Theo. Open morning and noon only. */
@Author(name = "TBD", date = "2026-12-01")
public class Church extends Place {
    public Church() {
        super("Church", Set.of(Phase.MORNING, Phase.NOON));
    }
}
