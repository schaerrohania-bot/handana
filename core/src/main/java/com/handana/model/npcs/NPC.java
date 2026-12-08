package com.handana.model.npcs;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Schedulable;
import com.handana.engine.time.Phase;
import com.handana.model.places.Place;
import com.handana.util.Slug;

import java.util.EnumSet;
import java.util.Set;

/** Any character: name, age group, when they are around, greeting and preferences. */
@Author(name = "TBD", date = "2026-12-01")
public abstract class NPC implements Schedulable {
    private final String name;
    private final AgeGroup ageGroup;
    private final Set<Phase> availablePhases;
    private final String greeting;
    private final PreferenceProfile preferences;

    protected NPC(
            String name,
            AgeGroup ageGroup,
            Set<Phase> availablePhases,
            String greeting,
            PreferenceProfile preferences) {
        this.name = name;
        this.ageGroup = ageGroup;
        this.availablePhases =
                availablePhases == null || availablePhases.isEmpty()
                        ? EnumSet.noneOf(Phase.class)
                        : EnumSet.copyOf(availablePhases);
        this.greeting = greeting == null ? "" : greeting;
        this.preferences = preferences == null ? PreferenceProfile.NONE : preferences;
    }

    @Override
    public boolean isAvailable(Phase phase) {
        return availablePhases.contains(phase);
    }

    /** First phase (in day order) in which this NPC can be found. */
    public Phase getNextAvailablePhase() {
        for (Phase p : Phase.values()) {
            if (availablePhases.contains(p)) return p;
        }
        return Phase.MORNING;
    }

    public String getName() {
        return name;
    }

    /** Stable id, also the portrait file name: assets/art/npcs/{id}.png */
    public String getId() {
        return Slug.of(name);
    }

    public AgeGroup getAgeGroup() {
        return ageGroup;
    }

    public String getGreeting() {
        return greeting;
    }

    public PreferenceProfile getPreferences() {
        return preferences;
    }

    /**
     * Where this person can be talked to. By default anywhere, because they are reached by phone
     * (non-locals, celebrities). Locals, the priest and vendors override this.
     */
    public boolean isFoundAt(Place place) {
        return true;
    }
}
