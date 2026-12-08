package com.handana.ui.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.handana.annotations.Author;
import com.handana.archetypes.Archetype;
import com.handana.engine.core.GameEngine;
import com.handana.model.player.PlayerNames;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.graphics.SceneRenderer;

/**
 * The Base Guy types their own name here (letters and spaces, up to 12). Enter confirms, Backspace
 * deletes.
 */
@Author(name = "TBD", date = "2026-12-01")
public class NameEntryState extends GameState {
    private final Archetype archetype;
    private final StringBuilder typed = new StringBuilder();
    private float time;

    public NameEntryState(HandanaGame g, GameEngine e, SceneRenderer r, Archetype archetype) {
        super(g, e, r);
        this.archetype = archetype;
        // libGDX delivers typed characters through an input processor.
        Gdx.input.setInputProcessor(
                new InputAdapter() {
                    @Override
                    public boolean keyTyped(char character) {
                        if (PlayerNames.isAllowed(character)
                                && typed.length() < PlayerNames.MAX_LENGTH) {
                            typed.append(character);
                        }
                        return true;
                    }
                });
    }

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE) && typed.length() > 0) {
            typed.deleteCharAt(typed.length() - 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            engine.startNewGame(archetype, PlayerNames.clean(typed.toString()));
            game.setState(new StoryState(game, engine, renderer));
        }
    }

    @Override
    public void update(float delta) {
        time += delta;
    }

    @Override
    public void render() {
        String cursor = ((int) (time * 2) % 2 == 0) ? "_" : " ";
        begin();
        renderer.drawBox(0, 0, SceneRenderer.WIDTH, SceneRenderer.HEIGHT, 0.08f, 0.1f, 0.16f, 1f);
        renderer.drawText("Enter your name", 300, 340);
        renderer.drawText(typed + cursor, 300, 300);
        renderer.drawText("Letters and spaces only (max 12). Enter: confirm", 190, 60);
        end();
    }

    /** Hands the keyboard back to normal polling when this screen closes. */
    @Override
    public void dispose() {
        Gdx.input.setInputProcessor(null);
    }
}
