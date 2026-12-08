package com.handana.ui.states;

import com.badlogic.gdx.utils.Align;
import com.handana.annotations.Author;
import com.handana.data.content.DialogueBank;
import com.handana.engine.core.GameEngine;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.graphics.SceneRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * The opening story: shared panels, then the archetype's own panel, then the Day 1 arrival scene.
 * Panel N uses art/story/panel_N.png. TODO(story): the Day 1 plaza introduction line for IDGAF
 * differs in the doc and is not in dialogue.json yet.
 */
@Author(name = "TBD", date = "2026-12-01")
public class StoryState extends GameState {
    private final List<String> panels = new ArrayList<>();
    private int index;

    public StoryState(HandanaGame g, GameEngine e, SceneRenderer r) {
        super(g, e, r);
        DialogueBank bank = e.getData().getDialogue();
        panels.addAll(bank.getOpeningShared());
        panels.add(bank.getArchetypeOpening(e.getContext().getPlayer().getArchetype().getName()));
        panels.addAll(bank.getArrival(e.getContext().getPlayer().getArchetype().getKey()));
    }

    @Override
    public void handleInput() {
        if (!confirmPressed()) return;
        index++;
        if (index >= panels.size()) {
            engine.beginDay();
            game.setState(new DayState(game, engine, renderer));
        }
    }

    @Override
    public void update(float delta) {}

    @Override
    public void render() {
        if (index >= panels.size()) return;
        begin();
        renderer.drawFullscreen(ArtCatalog.storyPanel(index + 1));
        renderer.drawBox(0, 0, SceneRenderer.WIDTH, 170, 0f, 0f, 0f, 0.75f);
        renderer.getAssets().font().setColor(1, 1, 1, 1);
        renderer.getAssets()
                .font()
                .draw(
                        renderer.getBatch(),
                        panels.get(index),
                        30,
                        160,
                        SceneRenderer.WIDTH - 60,
                        Align.left,
                        true);
        end();
    }
}
