package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;

import java.util.Set;

/** The town plaza, where the fiesta happens. */
@Author(name = "TBD", date = "2026-12-01")
public class Plaza extends Place {
    public Plaza() {
        super("Town Plaza", Set.of(Phase.MORNING, Phase.NOON, Phase.NIGHT));
    }
}
