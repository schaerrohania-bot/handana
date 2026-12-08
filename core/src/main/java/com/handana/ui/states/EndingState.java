package com.handana.ui.states;

import com.handana.annotations.Author;
import com.handana.endings.EndingId;
import com.handana.engine.core.GameEngine;
import com.handana.scoring.core.ScoreResult;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.graphics.SceneRenderer;

import java.util.List;

/**
 * Score breakdown, then the ending. Art: art/endings/{id}.png. TODO(endings): ending and archetype
 * ending texts (design doc 3.5) still need to be added to endings.json.
 */
@Author(name = "TBD", date = "2026-12-01")
public class EndingState extends GameState {
    private final ScoreResult result;
    private final List<String> lines;
    private int page;

    public EndingState(HandanaGame g, GameEngine e, SceneRenderer r, ScoreResult result) {
        super(g, e, r);
        this.result = result;
        String archetypeKey = e.getContext().getPlayer().getArchetype().getKey();
        this.lines =
                e.getData()
                        .getEndingTexts()
                        .textFor(EndingId.valueOf(result.getEndingId()), archetypeKey);
    }

    /** Enter goes through the ending text first, then the score, then back to the title. */
    @Override
    public void handleInput() {
        if (!confirmPressed()) return;
        if (page < lines.size()) {
            page++;
        } else {
            game.setState(new TitleState(game, engine, renderer));
        }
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
        if (page < lines.size()) {
            renderer.getAssets().font().setColor(1, 1, 1, 1);
            renderer.getAssets()
                    .font()
                    .draw(
                            renderer.getBatch(),
                            lines.get(page),
                            40,
                            330,
                            SceneRenderer.WIDTH - 80,
                            com.badlogic.gdx.utils.Align.left,
                            true);
            renderer.drawText("Press Enter to continue", 20, 30);
            end();
            return;
        }
        renderer.drawText(
                result.getEndingId() + "   Score: " + (int) result.getTotalScore() + "/100",
                20,
                570);
        float y = 530;
        for (var entry : result.getBreakdown().entrySet()) {
            renderer.drawText(
                    String.format("%-20s %6.1f", entry.getKey(), entry.getValue()), 20, y);
            y -= 22;
        }
        renderer.drawText("Press Enter to return to the title", 20, 30);
        end();
    }
}
