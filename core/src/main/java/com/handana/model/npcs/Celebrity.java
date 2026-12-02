package com.handana.model.npcs;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;

import java.util.Set;

/** A celebrity the player can book by phone. */
@Author(name = "TBD", date = "2026-12-01")
public class Celebrity extends NPC {
    public Celebrity(
            String name,
            AgeGroup ageGroup,
            Set<Phase> phases,
            String greeting,
            PreferenceProfile prefs) {
        super(name, ageGroup, phases, greeting, prefs);
    }
}
