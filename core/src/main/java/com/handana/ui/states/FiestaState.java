package com.handana.ui.states;

import com.handana.annotations.Author;
import com.handana.engine.core.GameEngine;
import com.handana.scoring.core.ScoreResult;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.graphics.SceneRenderer;

/**
 * Fiesta day (design doc 3.4). The score is worked out once on entry; this state then steps through
 * the scenes. TODO(fiesta-scenes): draw each scene with its reaction dialogue (see GuestReactions
 * for per-guest data).
 */
@Author(name = "TBD", date = "2026-12-01")
public class FiestaState extends GameState {
    private static final String[] SCENES = {
        "Church bells at dawn, banderitas flapping",
        "Procession",
        "Plaza reveal",
        "Food reveal, tray by tray",
        "Guests arrive by group",
        "Stage",
        "Closing"
    };

    private final ScoreResult result;
    private int scene;

    public FiestaState(HandanaGame g, GameEngine e, SceneRenderer r) {
        super(g, e, r);
        this.result = e.resolveFiesta();
    }

    @Override
    public void handleInput() {
        if (!confirmPressed()) return;
        scene++;
        if (scene >= SCENES.length) game.setState(new EndingState(game, engine, renderer, result));
    }

    @Override
    public void update(float delta) {}

    @Override
    public void render() {
        if (scene >= SCENES.length) return;
        begin();
        renderer.drawBox(0, 0, SceneRenderer.WIDTH, SceneRenderer.HEIGHT, 0.12f, 0.1f, 0.08f, 1f);
        renderer.drawText("Fiesta day  (" + (scene + 1) + "/" + SCENES.length + ")", 20, 330);
        renderer.drawText(SCENES[scene], 20, 280);
        end();
    }
}
