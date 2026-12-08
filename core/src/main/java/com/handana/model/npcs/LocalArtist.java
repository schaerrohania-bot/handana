package com.handana.model.npcs;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.model.places.Place;
import com.handana.model.places.Plaza;

import java.util.Set;

/** A local performer the player can book. */
@Author(name = "TBD", date = "2026-12-01")
public class LocalArtist extends NPC {
    public LocalArtist(
            String name,
            AgeGroup ageGroup,
            Set<Phase> phases,
            String greeting,
            PreferenceProfile prefs) {
        super(name, ageGroup, phases, greeting, prefs);
    }

    /**
     * Local artists can be seen at the Plaza. TODO(local-artists): no other local-artist features
     * yet.
     */
    @Override
    public boolean isFoundAt(Place place) {
        return place instanceof Plaza;
    }
}
