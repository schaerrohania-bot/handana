package com.handana.model.npcs;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;

import java.util.Set;

/** A townsperson who always comes to the fiesta. */
@Author(name = "TBD", date = "2026-12-01")
public class Local extends NPC {
    public Local(
            String name,
            AgeGroup ageGroup,
            Set<Phase> phases,
            String greeting,
            PreferenceProfile prefs) {
        super(name, ageGroup, phases, greeting, prefs);
    }
}
