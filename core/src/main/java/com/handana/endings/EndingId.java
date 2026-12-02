package com.handana.endings;

import com.handana.annotations.Author;

/** Every ending in the game. Secret endings come first because they win ties (design doc 3.5). */
@Author(name = "TBD", date = "2026-12-01")
public enum EndingId {
    AMBULANCE_FIESTA,
    WALANG_FIESTA,
    LECHON_LANG,
    BEST,
    GOOD,
    MEH,
    BAD;

    public boolean isSecret() {
        return ordinal() < BEST.ordinal();
    }
}
