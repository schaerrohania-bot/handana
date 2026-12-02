package com.handana.data.factories;

import com.handana.annotations.Author;
import com.handana.archetypes.Archetype;
import com.handana.archetypes.BaseGuy;
import com.handana.archetypes.Efficient;
import com.handana.archetypes.Idgaf;
import com.handana.archetypes.PeoplePleaser;
import com.handana.archetypes.Perfectionist;
import com.handana.archetypes.Procrastinator;

import java.util.List;
import java.util.Locale;

/** Creates archetypes from their name or key. */
@Author(name = "TBD", date = "2026-12-01")
public class ArchetypeFactory {

    /** Accepts "People Pleaser", "PEOPLE_PLEASER", "peoplepleaser" ... Unknown keys fail loudly. */
    public Archetype create(String key) {
        if (key == null) throw new IllegalArgumentException("Archetype key is missing");
        return switch (key.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT)) {
            case "BASEGUY" -> new BaseGuy();
            case "PROCRASTINATOR" -> new Procrastinator();
            case "PERFECTIONIST" -> new Perfectionist();
            case "EFFICIENT" -> new Efficient();
            case "PEOPLEPLEASER" -> new PeoplePleaser();
            case "IDGAF" -> new Idgaf();
            default -> throw new IllegalArgumentException("Unknown archetype: " + key);
        };
    }

    /** All archetypes in the order the select screen shows them (design doc 1.6). */
    public List<Archetype> createAll() {
        return List.of(
                new BaseGuy(),
                new Procrastinator(),
                new Perfectionist(),
                new Efficient(),
                new PeoplePleaser(),
                new Idgaf());
    }
}
