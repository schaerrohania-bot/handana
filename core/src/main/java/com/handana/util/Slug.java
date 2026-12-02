package com.handana.util;

import com.handana.annotations.Author;

import java.util.Locale;

/**
 * Turns display names into stable ids ("Mang Tomas" -> "mang_tomas"). Used for art file names and
 * lookups.
 */
@Author(name = "TBD", date = "2026-12-01")
public final class Slug {
    private Slug() {}

    /** Turns "Mang Tomas" into "mang_tomas". */
    public static String of(String name) {
        if (name == null) return "";
        return name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
    }
}
