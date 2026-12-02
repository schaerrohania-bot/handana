package com.handana.ui.states;

import com.handana.annotations.Author;
import com.handana.endings.EndingId;
import com.handana.engine.core.GameEngine;
import com.handana.scoring.core.ScoreResult;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.graphics.SceneRenderer;

/**
 * Score breakdown, then the ending. Art: art/endings/{id}.png. TODO(endings): ending and archetype
 * ending texts (design doc 3.5) still need to be added to endings.json.
 */
@Author(name = "TBD", date = "2026-12-01")
public class EndingState extends GameState {
    private final ScoreResult result;

    public EndingState(HandanaGame g, GameEngine e, SceneRenderer r, ScoreResult result) {
        super(g, e, r);
        this.result = result;
    }

    @Override
    public void handleInput() {
        if (confirmPressed()) game.setState(new TitleState(game, engine, renderer));
    }

    @Override
    public void update(float delta) {}

    @Override
    public void render() {
        begin();
        renderer.drawImage(
                ArtCatalog.ending(EndingId.valueOf(result.getEndingId())),
                0,
                0,
                SceneRenderer.WIDTH,
                SceneRenderer.HEIGHT);
        renderer.drawBox(0, 0, SceneRenderer.WIDTH, SceneRenderer.HEIGHT, 0f, 0f, 0f, 0.55f);
        renderer.drawText(
                result.getEndingId() + "   Score: " + (int) result.getTotalScore() + "/100",
                20,
                340);
        float y = 310;
        for (var entry : result.getBreakdown().entrySet()) {
            renderer.drawText(
                    String.format("%-20s %6.1f", entry.getKey(), entry.getValue()), 20, y);
            y -= 18;
        }
        renderer.drawText("Press Enter to return to the title", 20, 20);
        end();
    }
}
