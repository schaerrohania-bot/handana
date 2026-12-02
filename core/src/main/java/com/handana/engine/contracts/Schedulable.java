package com.handana.engine.contracts;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;

/** Something that is only available at certain times of day (NPCs and places). */
@Author(name = "TBD", date = "2026-12-01")
@FunctionalInterface
public interface Schedulable {
    boolean isAvailable(Phase phase);
}
