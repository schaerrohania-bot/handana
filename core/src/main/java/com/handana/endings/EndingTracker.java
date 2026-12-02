package com.handana.endings;

import com.handana.annotations.Author;
import com.handana.engine.contracts.GameObserver;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Remembers which endings were reached. Listens for events like "ENDING:BEST". */
@Author(name = "TBD", date = "2026-12-01")
public class EndingTracker implements GameObserver {
    public static final String PREFIX = "ENDING:";
    private final Set<String> unlocked = new LinkedHashSet<>();

    @Override
    public void onChange(Object event) {
        if (event != null && event.toString().startsWith(PREFIX)) {
            unlocked.add(event.toString().substring(PREFIX.length()));
        }
    }

    public Set<String> getUnlockedEndings() {
        return Collections.unmodifiableSet(unlocked);
    }
}
