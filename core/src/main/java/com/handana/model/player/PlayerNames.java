package com.handana.model.player;

import com.handana.annotations.Author;

/**
 * Cleans up the name a player types for the Base Guy: letters and spaces only, 12 characters at
 * most.
 */
@Author(name = "TBD", date = "2026-12-01")
public final class PlayerNames {
    public static final int MAX_LENGTH = 12;
    public static final String DEFAULT = "Player";

    private PlayerNames() {}

    /** True for the characters the name box accepts: A-Z, a-z and a space. */
    public static boolean isAllowed(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || c == ' ';
    }

    /**
     * Removes bad characters, squeezes extra spaces, cuts to 12 characters, and falls back to
     * "Player" if empty.
     */
    public static String clean(String typed) {
        if (typed == null) {
            return DEFAULT;
        }
        StringBuilder kept = new StringBuilder();
        for (char c : typed.toCharArray()) {
            if (isAllowed(c)) {
                kept.append(c);
            }
        }
        String squeezed = kept.toString().trim().replaceAll(" +", " ");
        if (squeezed.length() > MAX_LENGTH) {
            squeezed = squeezed.substring(0, MAX_LENGTH).trim();
        }
        return squeezed.isEmpty() ? DEFAULT : squeezed;
    }
}
