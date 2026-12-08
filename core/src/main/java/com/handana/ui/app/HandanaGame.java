package com.handana.ui.app;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.handana.annotations.Author;
import com.handana.data.GameData;
import com.handana.data.GameDataLoader;
import com.handana.engine.core.GameEngine;
import com.handana.ui.assets.GameAssets;
import com.handana.ui.assets.GdxResourceOpener;
import com.handana.ui.graphics.SceneRenderer;
import com.handana.ui.states.GameState;
import com.handana.ui.states.TitleState;

/** The libGDX entry point. Loads the data, then hands every frame to the current GameState. */
@Author(name = "TBD", date = "2026-12-01")
public class HandanaGame extends ApplicationAdapter {
    private GameAssets assets;
    private SceneRenderer renderer;
    private GameEngine engine;
    private FitViewport viewport;
    private GameState currentState;

    @Override
    public void create() {
        viewport = new FitViewport(SceneRenderer.WIDTH, SceneRenderer.HEIGHT);
        assets = new GameAssets();
        renderer = new SceneRenderer(assets);
        GameData data = GameDataLoader.load(new GdxResourceOpener());
        engine = new GameEngine(data);
        currentState = new TitleState(this, engine, renderer);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            toggleFullscreen();
        }
        ScreenUtils.clear(0f, 0f, 0f, 1f); // black: these are the bars around the 4:3 picture
        viewport.apply();
        GameState state = currentState; // a state may replace itself during handleInput
        state.handleInput();
        state.update(Gdx.graphics.getDeltaTime());
        if (state == currentState) state.render();
    }

    public void setState(GameState next) {
        if (currentState != null) currentState.dispose();
        currentState = next;
    }

    public FitViewport getViewport() {
        return viewport;
    }

    @Override
    public void dispose() {
        if (currentState != null) currentState.dispose();
        renderer.dispose();
        assets.dispose();
    }

    /** F11: full screen keeps the 4:3 picture and fills the rest with black bars. */
    private void toggleFullscreen() {
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode((int) SceneRenderer.WIDTH, (int) SceneRenderer.HEIGHT);
        } else {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }
    }
}
