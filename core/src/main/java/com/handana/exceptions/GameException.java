package com.handana.exceptions;

import com.handana.annotations.Author;
@Author(name = "TBD", date = "2026-12-01")
public abstract class GameException extends Exception {
    private static final long serialVersionUID = 1L;

    public GameException(String message) { super(message); }
    public GameException(String message, Throwable cause) { super(message, cause); }
}
