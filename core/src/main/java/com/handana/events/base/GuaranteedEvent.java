package com.handana.events.base;

import com.handana.annotations.Author;

/** A big event that always happens in the middle of the week (Bagyo, Viral Post, Election). */
@Author(name = "TBD", date = "2026-12-01")
public abstract class GuaranteedEvent extends GameEvent {
    protected GuaranteedEvent(String id, String title) {
        super(id, title);
    }
}
