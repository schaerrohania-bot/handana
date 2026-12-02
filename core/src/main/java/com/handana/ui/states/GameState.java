package com.handana.ui.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.handana.annotations.Author;
import com.handana.engine.core.GameEngine;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.graphics.SceneRenderer;

/**
 * One screen of the game (State pattern). The game calls handleInput, update, render once per
 * frame.
 */
@Author(name = "TBD", date = "2026-12-01")
public abstract class GameState {
    protected final HandanaGame game;
    protected final GameEngine engine;
    protected final SceneRenderer renderer;

    protected GameState(HandanaGame game, GameEngine engine, SceneRenderer renderer) {
        this.game = game;
        this.engine = engine;
        this.renderer = renderer;
    }

    public abstract void handleInput();

    public abstract void update(float delta);

    public abstract void render();

    public void dispose() {}

    /** Enter, Space or a tap/click. */
    protected static boolean confirmPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.justTouched();
    }

    protected void begin() {
        renderer.begin(game.getViewport().getCamera().combined);
    }

    protected void end() {
        renderer.end();
    }
}
