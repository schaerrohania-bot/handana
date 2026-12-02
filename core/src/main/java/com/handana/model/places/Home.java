package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;

import java.util.Set;

/** Where the player sleeps. */
@Author(name = "TBD", date = "2026-12-01")
public class Home extends Place {
    public Home() {
        super("Home", Set.of(Phase.MORNING, Phase.NOON, Phase.NIGHT));
    }
}
