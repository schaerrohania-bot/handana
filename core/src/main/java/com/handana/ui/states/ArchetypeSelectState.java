package com.handana.ui.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.handana.annotations.Author;
import com.handana.archetypes.Archetype;
import com.handana.data.factories.ArchetypeFactory;
import com.handana.engine.core.GameEngine;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.graphics.SceneRenderer;

import java.util.List;
import java.util.Map;

/**
 * Left/Right to browse, Enter to pick. Shows sprite, pros, cons, starting AP and number of days
 * (doc 1.2).
 */
@Author(name = "TBD", date = "2026-12-01")
public class ArchetypeSelectState extends GameState {
    private final List<Archetype> options = new ArchetypeFactory().createAll();
    private int selected;

    public ArchetypeSelectState(HandanaGame g, GameEngine e, SceneRenderer r) {
        super(g, e, r);
    }

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT))
            selected = (selected + options.size() - 1) % options.size();
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT))
            selected = (selected + 1) % options.size();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            Archetype chosen = options.get(selected);
            if (chosen.asksForName()) {
                game.setState(new NameEntryState(game, engine, renderer, chosen));
            } else {
                engine.startNewGame(chosen);
                game.setState(new StoryState(game, engine, renderer));
            }
        }
    }

    @Override
    public void update(float delta) {}

    @Override
    public void render() {
        Archetype a = options.get(selected);
        Map<String, Object> info = engine.getData().getDialogue().getArchetypeInfo(a.getName());
        begin();
        renderer.drawBox(0, 0, SceneRenderer.WIDTH, SceneRenderer.HEIGHT, 0.08f, 0.1f, 0.16f, 1f);
        renderer.drawImage(ArtCatalog.archetype(a), 40, 90, 160, 200);
        renderer.drawText("< " + a.getName() + " >", 230, 320);
        renderer.drawText("Character: " + info.getOrDefault("character", "?"), 230, 290);
        renderer.drawText("Starting AP: " + info.getOrDefault("startingAp", "?"), 230, 268);
        renderer.drawText("Days: " + a.getTotalDays(), 230, 246);
        float y = 214;
        for (Object pro : list(info.get("pros"))) {
            renderer.drawText("+ " + pro, 230, y);
            y -= 20;
        }
        for (Object con : list(info.get("cons"))) {
            renderer.drawText("- " + con, 230, y);
            y -= 20;
        }
        renderer.drawText("Left/Right: browse    Enter: choose", 20, 24);
        end();
    }

    private static List<?> list(Object o) {
        return o instanceof List<?> l ? l : List.of();
    }
}
