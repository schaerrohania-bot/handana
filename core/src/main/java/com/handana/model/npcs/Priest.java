package com.handana.model.npcs;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;

import java.util.Set;

/** Padre Theo, needed for the procession. */
@Author(name = "TBD", date = "2026-12-01")
public class Priest extends NPC {
    public Priest(
            String name,
            AgeGroup ageGroup,
            Set<Phase> phases,
            String greeting,
            PreferenceProfile prefs) {
        super(name, ageGroup, phases, greeting, prefs);
    }
}
