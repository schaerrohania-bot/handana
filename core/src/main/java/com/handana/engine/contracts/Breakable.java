package com.handana.engine.contracts;

import com.handana.annotations.Author;

/** Something that can break after an event (decorations). */
@Author(name = "TBD", date = "2026-12-01")
@FunctionalInterface
public interface Breakable {
    boolean rollBreak(Roller roller);
}
