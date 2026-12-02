package com.handana.model.npcs;

import com.handana.annotations.Author;

import java.util.Locale;

/** Child, teen, adult or elder. Picks which dialogue templates an NPC uses. */
@Author(name = "TBD", date = "2026-12-01")
public enum AgeGroup {
    CHILD,
    TEEN,
    ADULT,
    ELDER;

    /** Turns text like "Teen" into an AgeGroup. */
    public static AgeGroup parse(String text) {
        return valueOf(text.trim().toUpperCase(Locale.ROOT));
    }

    /** Key used by the ask-around templates in dialogue.json ("Child", "Teen", ...). */
    public String templateKey() {
        return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
    }
}
