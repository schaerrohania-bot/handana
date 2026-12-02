package com.handana.model.places;

import com.handana.annotations.Author;

/** Panel navigation directions on the town map (see the map diagram in the design doc). */
@Author(name = "TBD", date = "2026-12-01")
public enum Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT;

    /** The reverse direction (up becomes down). */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
