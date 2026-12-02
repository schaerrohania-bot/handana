package com.handana.ui.hud;

import com.handana.annotations.Author;
import com.handana.engine.contracts.GameObserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Everything that happened today, shown on the day summary. Call clear() when a new day starts. */
@Author(name = "TBD", date = "2026-12-01")
public class DaySummaryLog implements GameObserver {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void onChange(Object event) {
        if (event != null) entries.add(event.toString());
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public void clear() {
        entries.clear();
    }
}
