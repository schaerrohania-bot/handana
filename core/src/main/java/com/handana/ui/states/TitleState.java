package com.handana.ui.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.handana.annotations.Author;
import com.handana.engine.core.GameEngine;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.graphics.SceneRenderer;

/** Pixel title logo over a background. Press any key or tap to continue; Esc quits. */
@Author(name = "TBD", date = "2026-12-01")
public class TitleState extends GameState {
    private float time;

    public TitleState(HandanaGame g, GameEngine e, SceneRenderer r) {
        super(g, e, r);
    }

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY) || confirmPressed()) {
            game.setState(new MenuState(game, engine, renderer));
        }
    }

    @Override
    public void update(float delta) {
        time += delta;
    }

    @Override
    public void render() {
        begin();
        renderer.drawFullscreen(ArtCatalog.TITLE_BACKGROUND);
        renderer.drawImage(ArtCatalog.TITLE_LOGO, 250, 330, 300, 130);
        if ((int) (time * 2) % 2 == 0) renderer.drawText("Press any key / tap to play", 290, 220);
        renderer.drawText("Esc: Quit", 20, 30);
        end();
    }
}
