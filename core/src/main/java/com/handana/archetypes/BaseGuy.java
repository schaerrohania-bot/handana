package com.handana.archetypes;

import com.handana.annotations.Author;

/** Base Guy: no pros, no cons. The only archetype where the player types their own name. */
@Author(name = "TBD", date = "2026-12-01")
public class BaseGuy extends Archetype {
    @Override
    public String getName() {
        return "Base Guy";
    }

    @Override
    public String getKey() {
        return "BASE_GUY";
    }

    @Override
    public int getTotalDays() {
        return 7;
    }

    @Override
    public boolean asksForName() {
        return true;
    }
}
