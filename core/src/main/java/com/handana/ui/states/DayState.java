package com.handana.ui.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.handana.actions.BuyAction;
import com.handana.actions.CommandAction;
import com.handana.actions.MoveAction;
import com.handana.actions.SleepAction;
import com.handana.annotations.Author;
import com.handana.engine.contracts.GameObserver;
import com.handana.engine.core.GameEngine;
import com.handana.exceptions.GameException;
import com.handana.model.items.Item;
import com.handana.model.npcs.NPC;
import com.handana.model.places.Direction;
import com.handana.model.places.Place;
import com.handana.ui.app.HandanaGame;
import com.handana.ui.assets.ArtCatalog;
import com.handana.ui.graphics.SceneRenderer;
import com.handana.ui.hud.DaySummaryLog;
import com.handana.ui.hud.HudPanel;
import com.handana.ui.layout.PlaceLayout;
import com.handana.ui.layout.Rect;
import com.handana.ui.scene.DialogueSession;
import com.handana.ui.scene.GameMessages;
import com.handana.ui.scene.Hotspot;
import com.handana.ui.scene.PhoneModel;
import com.handana.ui.scene.PlaceSceneBuilder;

import java.util.List;

/**
 * Where the player spends the day. Click the arrows to look at the neighbouring place; click "Go"
 * to walk there. In the place you are standing in, click a person to talk, click Buy in a shop, or
 * click Sleep at Home. The Phone button opens the list of relatives and friends to invite.
 *
 * <p>Keyboard still works: arrows look around, Enter goes, S sleeps at Home, P opens the phone, Esc
 * closes a window. All the "what is here / what does this do" decisions are made by the classes in
 * ui.scene (tested without a window); this class only reads the mouse and draws.
 */
@Author(name = "TBD", date = "2026-12-05")
public class DayState extends GameState {
    private enum Mode {
        PLACE,
        DIALOG,
        PHONE
    }

    private final HudPanel hud = new HudPanel();
    private final DaySummaryLog log = new DaySummaryLog();
    private String summaryPopupText = "";
    private String message = "";
    private Place previewed;
    private Mode mode = Mode.PLACE;
    private DialogueSession dialogue;
    private PhoneModel phone;
    private PhoneModel.Conversation conversation;
    private String conversationWith = "";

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

    // ---- input ------------------------------------------------------------------------------
    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            mode = Mode.PLACE;
            dialogue = null;
        }
        switch (mode) {
            case PHONE -> phoneInput();
            case DIALOG -> dialogInput();
            default -> placeInput();
        }
    }

    private void placeInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.P) || clicked(PlaceLayout.phoneButton())) {
            openPhone();
            return;
        }
        for (Direction d : Direction.values()) {
            if ((Gdx.input.isKeyJustPressed(keyFor(d)) || clicked(PlaceLayout.arrow(d)))
                    && previewed.getExit(d) != null) {
                previewed = previewed.getExit(d);
                return;
            }
        }
        var ctx = engine.getContext();
        Place here = ctx.getCurrentPlace();
        if (previewed != here) {
            boolean go =
                    Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || clicked(PlaceLayout.goButton());
            if (go && here.isAdjacentTo(previewed)) {
                run(new MoveAction(previewed));
                previewed = ctx.getCurrentPlace();
            }
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            run(new SleepAction());
            return;
        }
        if (!Gdx.input.justTouched()) {
            return;
        }
        Vector2 m = mouse();
        for (Hotspot h : PlaceSceneBuilder.build(ctx)) {
            if (!h.rect().contains(m.x, m.y)) {
                continue;
            }
            switch (h.kind()) {
                case NPC -> {
                    dialogue = new DialogueSession((NPC) h.target(), ctx);
                    mode = Mode.DIALOG;
                    return;
                }
                case BUY -> {
                    if (h.enabled()) {
                        run(new BuyAction((Item) h.target()));
                    } else {
                        message = "Not enough AP for " + h.label();
                    }
                    return;
                }
                case SLEEP -> {
                    run(new SleepAction());
                    return;
                }
                default -> {
                    // clicking the frame itself does nothing; the Buy button is the way to buy
                }
            }
        }
    }

    private void dialogInput() {
        List<DialogueSession.Option> options = dialogue.getOptions();
        for (int i = 0; i < options.size() && i < PlaceLayout.MAX_DIALOG_OPTIONS; i++) {
            if (clicked(PlaceLayout.dialogOption(i))) {
                dialogue.choose(options.get(i));
                if (dialogue.isClosed()) {
                    mode = Mode.PLACE;
                    dialogue = null;
                }
                return;
            }
        }
    }

    private void phoneInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)
                || clicked(PlaceLayout.phoneButton())
                || clicked(PlaceLayout.phoneClose())) {
            mode = Mode.PLACE;
            return;
        }
        if (clicked(PlaceLayout.phonePrev())) {
            phone.previousPage();
        }
        if (clicked(PlaceLayout.phoneNext())) {
            phone.nextPage();
        }
        List<PhoneModel.Entry> entries = phone.entries();
        for (int i = 0; i < entries.size(); i++) {
            if (!entries.get(i).invited() && clicked(PlaceLayout.phoneInviteButton(i))) {
                conversationWith = entries.get(i).guest().getName();
                conversation = phone.invite(entries.get(i).guest());
                return;
            }
        }
    }

    private void openPhone() {
        phone = new PhoneModel(engine.getContext());
        conversation = null;
        mode = Mode.PHONE;
    }

    private static int keyFor(Direction d) {
        return switch (d) {
            case UP -> Input.Keys.UP;
            case DOWN -> Input.Keys.DOWN;
            case LEFT -> Input.Keys.LEFT;
            case RIGHT -> Input.Keys.RIGHT;
        };
    }

    /** Runs an action and shows its result, or why it was refused. */
    private void run(CommandAction action) {
        var ctx = engine.getContext();
        if (!action.canDo(ctx)) {
            message = "You can't do that here.";
            return;
        }
        try {
            message = action.perform(ctx);
        } catch (GameException e) {
            message = GameMessages.of(e);
        }
    }

    // ---- day loop ---------------------------------------------------------------------------
    @Override
    public void update(float delta) {
        if (!engine.isDayOver()) {
            return;
        }
        engine.endDay();
        log.clear();
        mode = Mode.PLACE;
        dialogue = null;
        if (engine.isFiestaDay()) {
            game.setState(new FiestaState(game, engine, renderer));
        } else {
            engine.beginDay();
            previewed = engine.getContext().getCurrentPlace();
            message = "A new day begins.";
        }
    }

    // ---- drawing ----------------------------------------------------------------------------
    @Override
    public void render() {
        var ctx = engine.getContext();
        var phase = ctx.getScheduler().getCurrentPhase(ctx.getPlayer());
        boolean rainy = engine.getTodaysEvent().map(ev -> ev.getId().equals("Bagyo")).orElse(false);
        begin();
        renderer.drawPlace(ArtCatalog.place(previewed), phase, rainy);
        boolean here = previewed == ctx.getCurrentPlace();
        if (mode == Mode.PLACE) {
            if (here) {
                drawHotspots();
            }
            drawNavigation(here);
        }
        drawHud(phase.name());
        renderer.drawText(message.isEmpty() ? hud.getLatestStatus() : message, 10, 26);
        if (mode == Mode.DIALOG) {
            drawDialogue();
        } else if (mode == Mode.PHONE) {
            drawPhone();
        }
        end();
    }

    private void drawHud(String phaseName) {
        var ctx = engine.getContext();
        var player = ctx.getPlayer();
        renderer.drawBox(0, 560, 800, 40, 0f, 0f, 0f, 0.65f);
        renderer.drawText(
                player.getName()
                        + ":  Day "
                        + player.getCurrentDay()
                        + "/"
                        + player.getArchetype().getTotalDays()
                        + "   AP "
                        + player.getAp()
                        + "   "
                        + phaseName,
                10,
                594);
        renderer.drawText(
                "You are at: "
                        + ctx.getCurrentPlace().getName()
                        + (previewed == ctx.getCurrentPlace()
                                ? ""
                                : "     Looking at: " + previewed.getName()),
                10,
                576);
        renderer.drawButton(
                PlaceLayout.phoneButton(), "Phone", hovering(PlaceLayout.phoneButton()), true);
    }

    private void drawNavigation(boolean here) {
        var ctx = engine.getContext();
        String[] glyphs = {"^", "v", "<", ">"};
        for (Direction d : Direction.values()) {
            if (previewed.getExit(d) != null) {
                Rect r = PlaceLayout.arrow(d);
                renderer.drawButton(r, glyphs[d.ordinal()], hovering(r), true);
            }
        }
        if (!here) {
            Rect go = PlaceLayout.goButton();
            if (ctx.getCurrentPlace().isAdjacentTo(previewed)) {
                renderer.drawButton(go, "Go to " + previewed.getName(), hovering(go), true);
            } else {
                renderer.drawButton(go, "Too far: go step by step", false, false);
            }
        }
    }

    private void drawHotspots() {
        int itemIndex = 0;
        for (Hotspot h : PlaceSceneBuilder.build(engine.getContext())) {
            Rect r = h.rect();
            switch (h.kind()) {
                case NPC -> {
                    renderer.drawSprite(
                            h.artPath(), h.label(), new Rect(r.x(), r.y() + 16, r.w(), r.h() - 16));
                    renderer.drawTextCentered(
                            h.label(),
                            new Rect(r.x() - 15, r.y() - 8, r.w() + 30, 16),
                            com.badlogic.gdx.graphics.Color.WHITE);
                }
                case ITEM -> {
                    renderer.drawSlot(r);
                    renderer.drawSprite(h.artPath(), h.label(), PlaceLayout.itemSprite(itemIndex));
                    renderer.drawTextCentered(
                            h.label(),
                            new Rect(r.x(), r.top() - 76, r.w(), 16),
                            SceneRenderer.TEXT_DARK);
                    renderer.drawTextCentered(
                            h.apCost() + " AP",
                            new Rect(r.x(), r.top() - 94, r.w(), 16),
                            h.enabled() ? SceneRenderer.TEXT_DARK : SceneRenderer.TEXT_BAD);
                    itemIndex++;
                }
                case BUY, SLEEP -> renderer.drawButton(r, h.label(), hovering(r), h.enabled());
            }
        }
    }

    private void drawDialogue() {
        renderer.drawWindow(PlaceLayout.dialogWindow());
        NPC npc = dialogue.getNpc();
        renderer.drawSprite(
                ArtCatalog.npcPortrait(npc), npc.getName(), PlaceLayout.dialogPortrait());
        renderer.drawText(npc.getName(), 56, 214, SceneRenderer.TEXT_DARK);
        renderer.drawWrapped(dialogue.getText(), 150, 308, 600, SceneRenderer.TEXT_DARK);
        String hoverName = drawPreferenceRow("Likes:", dialogue.getLikes(), true, 218);
        String hoverName2 = drawPreferenceRow("Dislikes:", dialogue.getDislikes(), false, 172);
        if (!dialogue.getAllergyNote().isEmpty()) {
            renderer.drawText(dialogue.getAllergyNote(), 150, 134, SceneRenderer.TEXT_BAD);
        }
        String hover = hoverName != null ? hoverName : hoverName2;
        if (hover != null) {
            renderer.drawText(hover, 150, 112, SceneRenderer.TEXT_DARK);
        }
        List<DialogueSession.Option> options = dialogue.getOptions();
        for (int i = 0; i < options.size() && i < PlaceLayout.MAX_DIALOG_OPTIONS; i++) {
            Rect r = PlaceLayout.dialogOption(i);
            renderer.drawButton(r, options.get(i).getLabel(), hovering(r), true);
        }
    }

    /**
     * Draws a row of food/decoration sprites; returns the name of the one under the mouse, if any.
     */
    private String drawPreferenceRow(String title, List<String> names, boolean likes, float textY) {
        if (names.isEmpty()) {
            return null;
        }
        renderer.drawText(title, 150, textY, SceneRenderer.TEXT_DARK);
        String hovered = null;
        for (int i = 0; i < names.size() && i < PlaceLayout.MAX_PREFERENCE_SPRITES; i++) {
            Rect r = likes ? PlaceLayout.likeSprite(i) : PlaceLayout.dislikeSprite(i);
            renderer.drawSlot(new Rect(r.x() - 2, r.y() - 2, r.w() + 4, r.h() + 4));
            renderer.drawSprite(ArtCatalog.itemByName(names.get(i)), names.get(i), r);
            if (hovering(r)) {
                hovered = names.get(i);
            }
        }
        return hovered;
    }

    private void drawPhone() {
        renderer.drawWindow(PlaceLayout.phonePanel());
        renderer.drawText("Phone: relatives and friends", 120, 510, SceneRenderer.TEXT_DARK);
        renderer.drawButton(
                PlaceLayout.phoneClose(), "Close", hovering(PlaceLayout.phoneClose()), true);
        List<PhoneModel.Entry> entries = phone.entries();
        for (int i = 0; i < entries.size(); i++) {
            Rect row = PlaceLayout.phoneRow(i);
            PhoneModel.Entry entry = entries.get(i);
            renderer.drawSlot(row);
            renderer.drawText(entry.guest().getName(), 132, row.y() + 26, SceneRenderer.TEXT_DARK);
            Rect button = PlaceLayout.phoneInviteButton(i);
            if (entry.invited()) {
                renderer.drawButton(button, "Invited", false, false);
            } else {
                renderer.drawButton(button, "Invite", hovering(button), true);
            }
        }
        renderer.drawButton(PlaceLayout.phonePrev(), "<", hovering(PlaceLayout.phonePrev()), true);
        renderer.drawButton(PlaceLayout.phoneNext(), ">", hovering(PlaceLayout.phoneNext()), true);
        renderer.drawText(
                "Page " + (phone.getPage() + 1) + "/" + phone.pageCount(),
                300,
                170,
                SceneRenderer.TEXT_DARK);
        if (conversation != null) {
            Rect c = PlaceLayout.phoneConversation();
            renderer.drawWrapped(
                    "You: " + conversation.sent(),
                    c.x(),
                    c.top() - 2,
                    c.w(),
                    SceneRenderer.TEXT_DARK);
            renderer.drawWrapped(
                    conversationWith + ": " + conversation.reply(),
                    c.x(),
                    c.top() - 42,
                    c.w(),
                    SceneRenderer.TEXT_DARK);
        }
    }
}
