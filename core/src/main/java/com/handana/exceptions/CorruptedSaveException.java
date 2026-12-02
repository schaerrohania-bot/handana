package com.handana.exceptions;

import com.handana.annotations.Author;

/** The save file is broken or unreadable. The game starts a new one instead. */
@Author(name = "TBD", date = "2026-12-01")
public class CorruptedSaveException extends GameException {
    private static final long serialVersionUID = 1L;

    public CorruptedSaveException(String message) {
        super(message);
    }

    public CorruptedSaveException(String message, Throwable cause) {
        super(message, cause);
    }
}
