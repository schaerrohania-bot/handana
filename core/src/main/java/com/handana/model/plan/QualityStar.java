package com.handana.model.plan;

import com.handana.annotations.Author;

/** Food quality from broken to prismatic, each with a point value. */
@Author(name = "TBD", date = "2026-12-01")
public enum QualityStar {
    BROKEN(-1),
    NONE(0),
    BRONZE(1),
    SILVER(2),
    GOLD(3),
    PRISMATIC(10);

    private final int value;

    QualityStar(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
