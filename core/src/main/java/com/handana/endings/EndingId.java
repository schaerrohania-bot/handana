package com.handana.endings;

import com.handana.annotations.Author;

import java.util.Locale;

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

    /**
     * Finds an ending from loose text: "Walang Fiesta", "WALANG_FIESTA" and "walang-fiesta" all
     * work.
     */
    public static EndingId fromLooseName(String text) {
        String wanted = text.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT);
        for (EndingId id : values()) {
            if (id.name().replace("_", "").equals(wanted)) {
                return id;
            }
        }
        throw new IllegalArgumentException("Unknown ending: " + text);
    }
}
