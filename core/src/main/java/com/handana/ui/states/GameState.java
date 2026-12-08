package com.handana.ui.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.handana.annotations.Author;
import com.handana.engine.core.GameEngine;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.graphics.SceneRenderer;
import com.handana.ui.layout.Rect;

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

    /**
     * The mouse position on the 800x600 virtual screen (y goes up), also correct in letterboxed
     * full screen.
     */
    protected Vector2 mouse() {
        return game.getViewport().unproject(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
    }

    /** True if the mouse is over the rectangle right now. */
    protected boolean hovering(Rect r) {
        Vector2 m = mouse();
        return r.contains(m.x, m.y);
    }

    /** True if the player clicked inside the rectangle this frame. */
    protected boolean clicked(Rect r) {
        return Gdx.input.justTouched() && hovering(r);
    }
}
