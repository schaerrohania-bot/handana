package com.handana.ui.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.handana.annotations.Author;
import com.handana.engine.core.GameEngine;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.graphics.SceneRenderer;

/**
 * Play / Quit. TODO(menu): add "Continue" once a save slot location is chosen (SaveManager is
 * ready).
 */
@Author(name = "TBD", date = "2026-12-01")
public class MenuState extends GameState {
    private static final String[] OPTIONS = {"Play", "Quit"};
    private int selected;

    public MenuState(HandanaGame g, GameEngine e, SceneRenderer r) {
        super(g, e, r);
    }

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP))
            selected = (selected + OPTIONS.length - 1) % OPTIONS.length;
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) selected = (selected + 1) % OPTIONS.length;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (selected == 0) game.setState(new ArchetypeSelectState(game, engine, renderer));
            else Gdx.app.exit();
        }
    }

    @Override
    public void update(float delta) {}

    @Override
    public void render() {
        begin();
        renderer.drawFullscreen(ArtCatalog.TITLE_BACKGROUND);
        for (int i = 0; i < OPTIONS.length; i++) {
            renderer.drawText((i == selected ? "> " : "  ") + OPTIONS[i], 280, 200 - i * 30);
        }
        end();
    }
}
