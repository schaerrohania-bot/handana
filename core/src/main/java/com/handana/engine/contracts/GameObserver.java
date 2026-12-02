package com.handana.engine.contracts;

import com.handana.annotations.Author;

/** Anything that wants to hear when something happens in the game (HUD, to-do list, logs). */
@Author(name = "TBD", date = "2026-12-01")
@FunctionalInterface
public interface GameObserver {
    void onChange(Object event);
}
