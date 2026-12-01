package com.handana.model.npcs;

import com.handana.annotations.Author;
import java.util.Locale;

@Author(name = "TBD", date = "2026-12-01")
public enum AgeGroup {
    CHILD, TEEN, ADULT, ELDER;

    public static AgeGroup parse(String text) {
        return valueOf(text.trim().toUpperCase(Locale.ROOT));
    }

    /** Key used by the ask-around templates in dialogue.json ("Child", "Teen", ...). */
    public String templateKey() {
        return name().charAt(0) + name().substring(1).toLowerCase(Locale.ROOT);
    }
}
