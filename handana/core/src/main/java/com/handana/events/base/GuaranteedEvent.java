package com.handana.events.base;

import com.handana.annotations.Author;
@Author(name = "TBD", date = "2026-12-01")
public abstract class GuaranteedEvent extends GameEvent {
    protected GuaranteedEvent(String id, String title) { super(id, title); }
}
