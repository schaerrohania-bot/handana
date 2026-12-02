package com.handana.exceptions;

import com.handana.annotations.Author;
@Author(name = "TBD", date = "2026-12-01")
public class CorruptedSaveException extends GameException {
    private static final long serialVersionUID = 1L;

    public CorruptedSaveException(String message) { super(message); }
    public CorruptedSaveException(String message, Throwable cause) { super(message, cause); }
}
