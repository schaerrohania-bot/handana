package com.handana.ui.scene;

import com.handana.annotations.Author;
import com.handana.exceptions.GameException;
import com.handana.exceptions.InsufficientApException;
import com.handana.exceptions.NpcUnavailableException;
import com.handana.exceptions.PlaceClosedException;

/** Turns a rule failure into the short message the player sees. */
@Author(name = "TBD", date = "2026-12-05")
public final class GameMessages {
    private GameMessages() {}

    public static String of(GameException e) {
        if (e instanceof InsufficientApException ap) {
            return "Not enough AP. Missing: " + ap.getMissingAp();
        }
        if (e instanceof PlaceClosedException closed) {
            return closed.getPlaceName()
                    + " is closed. Opens in the "
                    + closed.getOpeningPhase().name().toLowerCase();
        }
        if (e instanceof NpcUnavailableException away) {
            return away.getNpcName()
                    + " is away. Back in the "
                    + away.getAvailablePhase().name().toLowerCase();
        }
        return e.getMessage();
    }
}
