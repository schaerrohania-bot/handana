package com.handana.exceptions;

import com.handana.annotations.Author;
@Author(name = "TBD", date = "2026-12-01")
public class InsufficientApException extends GameException {
    private static final long serialVersionUID = 1L;

    private final int missingAp;

    public InsufficientApException(int missingAp) {
        super("Not enough AP. Missing: " + missingAp);
        this.missingAp = missingAp;
    }

    public int getMissingAp() { return missingAp; }
}
