package com.handana.model.npcs;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import java.util.Set;

@Author(name = "TBD", date = "2026-12-01")
public class NonLocal extends NPC {
    public NonLocal(String name, AgeGroup ageGroup, Set<Phase> phases, String greeting, PreferenceProfile prefs) {
        super(name, ageGroup, phases, greeting, prefs);
    }
}
