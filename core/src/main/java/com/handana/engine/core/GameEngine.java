package com.handana.engine.core;

import com.handana.actions.CommandAction;
import com.handana.annotations.Author;
import com.handana.archetypes.Archetype;
import com.handana.data.GameData;
import com.handana.data.factories.ArchetypeFactory;
import com.handana.endings.EndingId;
import com.handana.endings.EndingSelector;
import com.handana.endings.EndingTracker;
import com.handana.engine.persistence.SaveManager;
import com.handana.events.base.GameEvent;
import com.handana.events.guaranteed.ElectionTakeover;
import com.handana.exceptions.CorruptedSaveException;
import com.handana.exceptions.GameException;
import com.handana.model.items.Talent;
import com.handana.model.npcs.NPC;
import com.handana.model.plan.Headcount;
import com.handana.model.player.Player;
import com.handana.scoring.core.EvaluationInput;
import com.handana.scoring.core.ScoreCalculator;
import com.handana.scoring.core.ScoreResult;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Facade: the UI talks to this one class. It runs the day loop (beginDay -> actions -> endDay,
 * repeated) and then {@link #resolveFiesta()}.
 */
@Author(name = "TBD", date = "2026-12-01")
public final class GameEngine {
    public static final String DEFAULT_PLAYER_NAME = "Player";

    /** What happened when a day began. */
    public record DayStart(int day, int ap, Optional<GameEvent> event) {}

    private final GameData data;
    private final SaveManager saveManager = new SaveManager();
    private final ArchetypeFactory archetypes = new ArchetypeFactory();
    private final EndingTracker endingTracker = new EndingTracker();
    private GameContext context;
    private EventManager eventManager;
    private GameEvent todaysEvent;
    private GameEvent endOfDayEvent;
    private String lastSystemMessage = "";

    public GameEngine(GameData data) {
        this.data = data;
        startNewGame(archetypes.create("BASE_GUY"));
    }

    /** Starts a fresh game with the default player name. */
    public void startNewGame(Archetype archetype) {
        startNewGame(archetype, DEFAULT_PLAYER_NAME);
    }

    /** Starts a game with the name the player typed (only the Base Guy asks for one). */
    public void startNewGame(Archetype archetype, String playerName) {
        startNewGame(new Player(playerName, archetype));
    }

    public void startNewGame(Player player) {
        context = GameContext.create(data, player);
        context.addObserver(endingTracker);
        eventManager = new EventManager(data.getDailyEventChancePercent());
        data.getGuaranteedEvents().forEach(eventManager::registerGuaranteed);
        data.getDailyEvents().forEach(eventManager::registerDaily);
        todaysEvent = null;
        endOfDayEvent = null;
    }

    // ---- the day loop
    // -----------------------------------------------------------------------------------

    /**
     * Wake up: roll AP, reset the day's shop closures and prices, roll the event, and offer the
     * daily favor.
     */
    public DayStart beginDay() {
        Player player = context.getPlayer();
        context.getWorld().startNewDay();
        context.getPriceCalculator().clearDaily();
        context.setSleepRequested(false);
        context.setTrayRerollUsed(false);
        context.clearPendingFavor();
        int ap = context.getScheduler().startDay(player, context.getRoller());

        int totalDays = player.getArchetype().getTotalDays();
        todaysEvent =
                eventManager
                        .rollDayEvent(player.getCurrentDay(), totalDays, context.getEventRoller())
                        .orElse(null);
        endOfDayEvent = null;
        if (todaysEvent != null) {
            if (todaysEvent.getTiming() == GameEvent.Timing.END_OF_DAY) {
                endOfDayEvent = todaysEvent;
            } else if (!todaysEvent.requiresChoice()) {
                todaysEvent.run(context);
            }
        }
        if (player.getArchetype().hasDailyFavor()) context.offerFavor(true);
        return new DayStart(player.getCurrentDay(), ap, Optional.ofNullable(todaysEvent));
    }

    /** Runs a player action (buy, move, talk...). */
    public void executeAction(CommandAction action) throws GameException {
        action.perform(context);
    }

    /** True when AP ran out, the player chose to sleep, or a power outage cut the day short. */
    public boolean isDayOver() {
        return context.isSleepRequested() || context.getScheduler().isDayOver(context.getPlayer());
    }

    /** Resolves the Election Takeover once the player has picked a sponsor (or stayed neutral). */
    public void chooseElectionSponsor(ElectionTakeover.Choice choice) {
        if (todaysEvent instanceof ElectionTakeover election) {
            election.setChoice(choice);
            election.run(context);
        }
    }

    /**
     * Runs the end-of-day event (Bagyo), counts a missed mandatory favor, and moves to the next
     * day.
     */
    public void endDay() {
        if (endOfDayEvent != null) endOfDayEvent.run(context);
        context.getPendingFavor()
                .filter(f -> f.mandatory())
                .ifPresent(f -> context.incrementMissedFavors());
        context.clearPendingFavor();
        Player player = context.getPlayer();
        player.advanceDay();
        context.getDeliveryQueue().collectDue(player.getCurrentDay(), context.getPlan());
        todaysEvent = null;
        endOfDayEvent = null;
    }

    /** The day after the last prep day. */
    public boolean isFiestaDay() {
        return context.getPlayer().getCurrentDay()
                > context.getPlayer().getArchetype().getTotalDays();
    }

    // ---- the fiesta
    // ---------------------------------------------------------------------------------------

    /**
     * Simulates fiesta day and returns the score with its ending set. If Viral Post happened, each
     * booked talent rolls a d20 first and cancels on 1-5. TODO(backup-talent): paying double AP for
     * a replacement is not offered yet.
     */
    public ScoreResult resolveFiesta() {
        var plan = context.getPlan();
        if (context.isTalentCancelRisk()) {
            for (Talent t : new ArrayList<>(plan.getTalents())) {
                if (context.getRoller().roll(20) <= 5) plan.removeTalent(t);
            }
        }
        Map<String, Integer> rolls = new HashMap<>();
        for (Talent t : plan.getTalents()) rolls.put(t.getName(), context.getRoller().roll(20));

        List<NPC> guests = new ArrayList<>(data.getLocals());
        guests.addAll(plan.getInvitedGuests());
        if (plan.isChurchContacted()) guests.add(data.getPriest());

        EvaluationInput input =
                EvaluationInput.create(
                        plan,
                        context.getPlayer().getArchetype(),
                        guests,
                        new Headcount().calculate(plan),
                        rolls,
                        context.getStoryPoints(),
                        context.getMissedFavors(),
                        context.getTotalApSpent());
        ScoreResult scored = new ScoreCalculator().calculate(input);
        EndingId ending = EndingSelector.fromRanges(data.getEndingRanges()).select(scored);
        context.notifyObservers(EndingTracker.PREFIX + ending.name());
        return scored.toBuilder().endingId(ending.name()).build();
    }

    // ---- saving
    // -------------------------------------------------------------------------------------------

    /** Writes the game to a save file. */
    public void save(File file) throws CorruptedSaveException {
        saveManager.save(
                file,
                context.getPlayer().getArchetype().getKey(),
                context.getPlayer(),
                context.getScheduler(),
                context.getPlan(),
                context.getDeliveryQueue(),
                context);
    }

    /** Loads a save; a bad file starts a new game and sets a message for the UI to show. */
    public void loadOrFallback(File file) {
        try {
            Archetype archetype = archetypes.create(saveManager.readArchetypeKey(file));
            startNewGame(archetype);
            saveManager.load(
                    file,
                    context.getPlayer(),
                    context.getScheduler(),
                    context.getPlan(),
                    context.getDeliveryQueue(),
                    context);
            lastSystemMessage = "Save loaded.";
        } catch (CorruptedSaveException | IllegalArgumentException e) {
            startNewGame(archetypes.create("BASE_GUY"));
            lastSystemMessage = "Save file corrupted. Started a new game.";
        }
    }

    public GameContext getContext() {
        return context;
    }

    public GameData getData() {
        return data;
    }

    public Optional<GameEvent> getTodaysEvent() {
        return Optional.ofNullable(todaysEvent);
    }

    public EndingTracker getEndingTracker() {
        return endingTracker;
    }

    public String getLastSystemMessage() {
        return lastSystemMessage;
    }
}
