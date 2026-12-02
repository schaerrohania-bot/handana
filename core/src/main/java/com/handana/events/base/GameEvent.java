package com.handana.events.base;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;

/** A random or guaranteed event. {@link #run} is the template method: scale, apply, notify. */
@Author(name = "TBD", date = "2026-12-01")
public abstract class GameEvent {
    public enum Timing {
        START_OF_DAY,
        END_OF_DAY
    }

    private final String id;
    private final String title;

    protected GameEvent(String id, String title) {
        this.id = id;
        this.title = title;
    }

    /** Applies the event with the archetype's scaling, then tells observers. */
    public final void run(GameContext context) {
        double scale =
                scalesWithArchetype()
                        ? context.getPlayer().getArchetype().eventScale(isGood())
                        : 1.0;
        context.setEventScale(scale);
        try {
            apply(context);
        } finally {
            context.setEventScale(1.0);
        }
        context.notifyObservers("Event: " + title);
    }

    /** What this event actually does. */
    public abstract void apply(GameContext context);

    public abstract boolean isGood();

    /** Daily events are halved/doubled by IDGAF; guaranteed events are not. */
    protected boolean scalesWithArchetype() {
        return false;
    }

    /** True if the player must choose before the event takes effect (Election Takeover). */
    public boolean requiresChoice() {
        return false;
    }

    public Timing getTiming() {
        return Timing.START_OF_DAY;
    }

    /** Stable id, also used by the UI for themes (e.g. the rainy overlay for "Bagyo"). */
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
}
