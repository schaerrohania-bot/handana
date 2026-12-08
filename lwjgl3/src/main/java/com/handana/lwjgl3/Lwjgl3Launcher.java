package com.handana.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.handana.ui.app.HandanaGame;

/** Opens the game window on desktop. The game itself is HandanaGame in the core module. */
public final class Lwjgl3Launcher {
    private Lwjgl3Launcher() {}

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Handana");
        config.useVsync(true);
        config.setForegroundFPS(60);
        // 4:3, the shape of the game (800x600; the art is 400x300 at an exact 2x).
        // F11 toggles full screen; black bars keep the picture 4:3.
        config.setWindowedMode(800, 600);
        // TODO(icon): config.setWindowIcon("art/ui/icon_128.png") once the icon exists.
        new Lwjgl3Application(new HandanaGame(), config);
    }
}
