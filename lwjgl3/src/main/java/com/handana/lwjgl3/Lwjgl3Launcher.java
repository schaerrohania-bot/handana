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
        // 16:9, an exact 2x of the 640x360 virtual resolution so pixel art stays sharp.
        config.setWindowedMode(1280, 720);
        // TODO(icon): config.setWindowIcon("art/ui/icon_128.png") once the icon exists.
        new Lwjgl3Application(new HandanaGame(), config);
    }
}
