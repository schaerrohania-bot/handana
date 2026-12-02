package com.handana.events.base;

import com.handana.annotations.Author;

/** A small random event that can happen on any day (30% chance). IDGAF scales these. */
@Author(name = "TBD", date = "2026-12-01")
public abstract class DailyEvent extends GameEvent {
    protected DailyEvent(String id, String title) {
        super(id, title);
    }

    @Override
    protected boolean scalesWithArchetype() {
        return true;
    }
}
