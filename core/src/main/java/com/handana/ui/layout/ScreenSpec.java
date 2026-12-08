package com.handana.ui.layout;

import com.handana.annotations.Author;

/**
 * The game is 4:3. Everything is placed on this 800x600 virtual screen; in full screen the picture
 * keeps its shape and black bars fill the rest. The art is drawn at 400x300, so every art pixel is
 * an exact 2x2 block.
 */
@Author(name = "TBD", date = "2026-12-05")
public final class ScreenSpec {
    public static final float WIDTH = 800f;
    public static final float HEIGHT = 600f;

    private ScreenSpec() {}
}
