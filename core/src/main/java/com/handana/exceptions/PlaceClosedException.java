package com.handana.exceptions;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;

/** The place is closed right now. Says which place and when it opens. */
@Author(name = "TBD", date = "2026-12-01")
public class PlaceClosedException extends GameException {
    private static final long serialVersionUID = 1L;

    private final String placeName;
    private final Phase openingPhase;

    public PlaceClosedException(String placeName, Phase openingPhase) {
        super(placeName + " is closed. Opens at " + openingPhase);
        this.placeName = placeName;
        this.openingPhase = openingPhase;
    }

    public String getPlaceName() {
        return placeName;
    }

    public Phase getOpeningPhase() {
        return openingPhase;
    }
}
