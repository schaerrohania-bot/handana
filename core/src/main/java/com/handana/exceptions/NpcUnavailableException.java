package com.handana.exceptions;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;

/** The NPC is away right now. Says who and when they come back. */
@Author(name = "TBD", date = "2026-12-01")
public class NpcUnavailableException extends GameException {
    private static final long serialVersionUID = 1L;

    private final String npcName;
    private final Phase availablePhase;

    public NpcUnavailableException(String npcName, Phase availablePhase) {
        super(npcName + " is away. Available at " + availablePhase);
        this.npcName = npcName;
        this.availablePhase = availablePhase;
    }

    public String getNpcName() {
        return npcName;
    }

    public Phase getAvailablePhase() {
        return availablePhase;
    }
}
