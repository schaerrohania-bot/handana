package com.handana.ui.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.handana.actions.ContactChurchAction;
import com.handana.actions.MoveAction;
import com.handana.actions.SleepAction;
import com.handana.annotations.Author;
import com.handana.engine.contracts.GameObserver;
import com.handana.engine.core.GameEngine;
import com.handana.exceptions.GameException;
import com.handana.exceptions.InsufficientApException;
import com.handana.exceptions.NpcUnavailableException;
import com.handana.exceptions.PlaceClosedException;
import com.handana.model.places.Direction;
import com.handana.model.places.Place;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.graphics.SceneRenderer;
import com.handana.ui.hud.DaySummaryLog;
import com.handana.ui.hud.HudPanel;

/**
 * Where the player spends the day. Arrow keys flip through neighbouring place panels (just
 * looking); Enter on the panel goes there. S sleeps, C contacts the church when standing in it.
 * TODO(action-menu): per-place menus (buy, order, invite, talk) are not drawn yet. The actions and
 * rules exist; this state only needs buttons that call engine.executeAction(...) and show the
 * result.
 */
@Author(name = "TBD", date = "2026-12-01")
public class DayState extends GameState {
    private final HudPanel hud = new HudPanel();
    private final DaySummaryLog log = new DaySummaryLog();
    private String summaryPopupText = "";
    private String message = "";
    private Place previewed;

    public DayState(HandanaGame g, GameEngine e, SceneRenderer r) {
        super(g, e, r);
        e.getContext().addObserver(hud);
        e.getContext().addObserver(log);
        // Anonymous class (design doc 5.8): a one-off observer for the day summary popup.
        e.getContext()
                .addObserver(
                        new GameObserver() {
                            @Override
                            public void onChange(Object event) {
                                summaryPopupText = String.valueOf(event);
                            }
                        });
        previewed = e.getContext().getCurrentPlace();
    }

    public String getSummaryPopupText() {
        return summaryPopupText;
    }

    @Override
    public void handleInput() {
        step(Input.Keys.UP, Direction.UP);
        step(Input.Keys.DOWN, Direction.DOWN);
        step(Input.Keys.LEFT, Direction.LEFT);
        step(Input.Keys.RIGHT, Direction.RIGHT);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.justTouched())
            run(new MoveAction(previewed));
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) run(new ContactChurchAction());
        if (Gdx.input.isKeyJustPressed(Input.Keys.S)) run(new SleepAction());
    }

    /** Looks at the panel next door. Looking costs nothing and does not move the player. */
    private void step(int key, Direction direction) {
        if (!Gdx.input.isKeyJustPressed(key)) return;
        Place next = previewed.getExit(direction);
        if (next != null) previewed = next;
    }

    private void run(com.handana.actions.CommandAction action) {
        if (!action.canDo(engine.getContext())) return;
        try {
            message = action.perform(engine.getContext());
            previewed = engine.getContext().getCurrentPlace();
        } catch (InsufficientApException e) {
            message = "Not enough AP. Missing: " + e.getMissingAp();
        } catch (PlaceClosedException e) {
            message =
                    e.getPlaceName()
                            + " is closed. Opens in the "
                            + e.getOpeningPhase().name().toLowerCase();
        } catch (NpcUnavailableException e) {
            message =
                    e.getNpcName()
                            + " is away. Back in the "
                            + e.getAvailablePhase().name().toLowerCase();
        } catch (GameException e) {
            message = e.getMessage();
        }
    }

    @Override
    public void update(float delta) {
        if (!engine.isDayOver()) return;
        engine.endDay();
        log.clear();
        if (engine.isFiestaDay()) {
            game.setState(new FiestaState(game, engine, renderer));
        } else {
            engine.beginDay();
            previewed = engine.getContext().getCurrentPlace();
            message = "A new day begins.";
        }
    }

    @Override
    public void render() {
        var ctx = engine.getContext();
        var phase = ctx.getScheduler().getCurrentPhase(ctx.getPlayer());
        boolean rainy = engine.getTodaysEvent().map(ev -> ev.getId().equals("Bagyo")).orElse(false);
        begin();
        renderer.drawPlace(ArtCatalog.place(previewed), phase, rainy);
        renderer.drawBox(0, SceneRenderer.HEIGHT - 44, SceneRenderer.WIDTH, 44, 0f, 0f, 0f, 0.6f);
        renderer.drawText(
                ctx.getPlayer().getName()
                        + ":  Day "
                        + ctx.getPlayer().getCurrentDay()
                        + "/"
                        + ctx.getPlayer().getArchetype().getTotalDays()
                        + "   AP "
                        + ctx.getPlayer().getAp()
                        + "   "
                        + phase
                        + "   At: "
                        + ctx.getCurrentPlace().getName(),
                10,
                SceneRenderer.HEIGHT - 12);
        renderer.drawText(
                "Viewing: " + previewed.getName() + "   (Enter: go, S: sleep, C: church)",
                10,
                SceneRenderer.HEIGHT - 30);
        renderer.drawText(message.isEmpty() ? hud.getLatestStatus() : message, 10, 24);
        renderer.drawText("To do: " + ctx.getToDoList().remainingRequired(), 10, 44);
        end();
    }
}
