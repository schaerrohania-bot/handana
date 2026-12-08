package com.handana.model.npcs;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.model.places.Home;
import com.handana.model.places.Place;
import com.handana.model.places.Plaza;

import java.util.Set;

/**
 * A townsperson who always comes to the fiesta. Most hang out at the Plaza; Aling Lisa (Mama) is at
 * Home.
 */
@Author(name = "TBD", date = "2026-12-01")
public class Local extends NPC {
    private final boolean livesAtHome;

    public Local(
            String name,
            AgeGroup ageGroup,
            Set<Phase> phases,
            String greeting,
            PreferenceProfile prefs) {
        this(name, ageGroup, phases, greeting, prefs, false);
    }

    public Local(
            String name,
            AgeGroup ageGroup,
            Set<Phase> phases,
            String greeting,
            PreferenceProfile prefs,
            boolean livesAtHome) {
        super(name, ageGroup, phases, greeting, prefs);
        this.livesAtHome = livesAtHome;
    }

    /** At the Plaza, or at Home for the person who lives there. */
    @Override
    public boolean isFoundAt(Place place) {
        return livesAtHome ? place instanceof Home : place instanceof Plaza;
    }
}
