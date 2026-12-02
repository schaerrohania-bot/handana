package com.handana.events.base;

import com.handana.annotations.Author;
@Author(name = "TBD", date = "2026-12-01")
public abstract class DailyEvent extends GameEvent {
    protected DailyEvent(String id, String title) { super(id, title); }

    @Override
    protected boolean scalesWithArchetype() { return true; }
}
