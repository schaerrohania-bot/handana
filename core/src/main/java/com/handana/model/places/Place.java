package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Schedulable;
import com.handana.engine.time.Phase;
import com.handana.util.Slug;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** A location on the town map. Has opening hours, exits to neighbouring places, and can close. */
@Author(name = "TBD", date = "2026-12-01")
public abstract class Place implements Schedulable {
    private final String name;
    private final Set<Phase> openPhases;
    private final Map<Direction, Place> exits = new EnumMap<>(Direction.class);
    private boolean closedForDay;
    private boolean closedPermanently;

    protected Place(String name, Set<Phase> openPhases) {
        this.name = name;
        this.openPhases =
                openPhases == null || openPhases.isEmpty()
                        ? EnumSet.noneOf(Phase.class)
                        : EnumSet.copyOf(openPhases);
    }

    @Override
    public boolean isAvailable(Phase phase) {
        return !closedForDay && !closedPermanently && openPhases.contains(phase);
    }

    public Phase getOpeningPhase() {
        for (Phase p : Phase.values()) {
            if (openPhases.contains(p)) return p;
        }
        return Phase.MORNING;
    }

    /** Links two places both ways, e.g. plaza.connect(Direction.LEFT, home). */
    public void connect(Direction direction, Place other) {
        exits.put(direction, other);
        other.exits.put(direction.opposite(), this);
    }

    public Place getExit(Direction direction) {
        return exits.get(direction);
    }

    public Map<Direction, Place> getExits() {
        return Collections.unmodifiableMap(exits);
    }

    public boolean isAdjacentTo(Place other) {
        return exits.containsValue(other);
    }

    public String getName() {
        return name;
    }

    /** Stable id, also the background file name: assets/art/places/{id}.png */
    public String getId() {
        return Slug.of(name);
    }

    public void setClosedForDay(boolean closedForDay) {
        this.closedForDay = closedForDay;
    }

    public void setClosedPermanently(boolean closedPermanently) {
        this.closedPermanently = closedPermanently;
    }

    /** Called at the start of each day: one-day closures (e.g. "out of stock") end. */
    public void startNewDay() {
        this.closedForDay = false;
    }
}
