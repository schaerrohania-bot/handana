package com.handana.ui.hud;

import com.handana.annotations.Author;
import com.handana.engine.contracts.GameObserver;

/** Keeps the latest status line for the HUD. */
@Author(name = "TBD", date = "2026-12-01")
public class HudPanel implements GameObserver {
    private String latestStatus = "";

    @Override
    public void onChange(Object event) {
        if (event != null) latestStatus = event.toString();
    }

    public String getLatestStatus() {
        return latestStatus;
    }
}
