package com.handana.engine.core;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.handana.annotations.Author;
import com.handana.data.GameData;
import com.handana.engine.contracts.GameObserver;
import com.handana.engine.contracts.Roller;
import com.handana.engine.contracts.Savable;
import com.handana.engine.dice.NormalRoller;
import com.handana.engine.dice.StarTable;
import com.handana.engine.pricing.PriceCalculator;
import com.handana.engine.time.DayScheduler;
import com.handana.engine.time.DeliveryQueue;
import com.handana.engine.time.Phase;
import com.handana.model.items.Item;
import com.handana.model.npcs.NPC;
import com.handana.model.places.Place;
import com.handana.model.places.Shop;
import com.handana.model.places.WorldMap;
import com.handana.model.plan.FiestaPlan;
import com.handana.model.plan.ToDoList;
import com.handana.model.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Everything one running game needs, handed to actions and events so they never reach for globals.
 */
@Author(name = "TBD", date = "2026-12-01")
public class GameContext implements Savable {
    private static final Gson GSON = new Gson();

    private final GameData data;
    private final Player player;
    private final FiestaPlan plan;
    private final DayScheduler scheduler;
    private final PriceCalculator priceCalculator;
    private final DeliveryQueue deliveryQueue;
    private final StarTable starTable;
    private final WorldMap world;
    private final ToDoList toDoList;
    private final List<GameObserver> observers = new ArrayList<>();
    private final Roller eventRoller = new NormalRoller();
    private Roller rollerOverride;
    private Place currentPlace;
    private int storyPoints;
    private int missedFavors;
    private int totalApSpent;
    private double eventScale = 1.0;
    private boolean talentCancelRisk;
    private boolean sleepRequested;
    private boolean trayRerollUsed;
    private FavorGenerator.FavorRequest pendingFavor;

    public GameContext(
            GameData data,
            Player player,
            FiestaPlan plan,
            DayScheduler scheduler,
            PriceCalculator priceCalculator,
            DeliveryQueue deliveryQueue,
            StarTable starTable,
            WorldMap world) {
        this.data = data;
        this.player = player;
        this.plan = plan;
        this.scheduler = scheduler;
        this.priceCalculator = priceCalculator;
        this.deliveryQueue = deliveryQueue;
        this.starTable = starTable;
        this.world = world;
        this.currentPlace = world.getHome();
        this.toDoList = new ToDoList(plan);
        this.observers.add(toDoList);
    }

    /** Standard wiring for a new game. */
    public static GameContext create(GameData data, Player player) {
        return new GameContext(
                data,
                player,
                new FiestaPlan(data),
                new DayScheduler(),
                PriceCalculator.forArchetype(player.getArchetype()),
                new DeliveryQueue(data),
                new StarTable(),
                new WorldMap(data.getVendors()));
    }

    /** Registers something to be told when the game changes. */
    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    /** Tells every observer what just happened. */
    public void notifyObservers(Object event) {
        for (GameObserver o : observers) o.onChange(event);
    }

    // ---- dice
    // -------------------------------------------------------------------------------------------
    /** The player's dice (best-of-two for IDGAF): wake-up, quality stars, talent rolls. */
    public Roller getRoller() {
        return rollerOverride != null ? rollerOverride : player.getArchetype().getRoller();
    }

    /** Dice for random events. IDGAF's lucky dice do not apply to daily events (design doc 1.6). */
    public Roller getEventRoller() {
        return rollerOverride != null ? rollerOverride : eventRoller;
    }

    /** Tests: force every roll. */
    public void useRoller(Roller roller) {
        this.rollerOverride = roller;
    }

    // ---- daily event scaling (IDGAF)
    // -------------------------------------------------------------------
    public double getEventScale() {
        return eventScale;
    }

    public void setEventScale(double eventScale) {
        this.eventScale = eventScale;
    }

    /** For "all or nothing" effects: at scale 0.5 the effect only happens half the time. */
    public boolean passesEventScale() {
        return eventScale >= 1.0 || getEventRoller().roll(100) <= eventScale * 100;
    }

    // ---- favors
    // ----------------------------------------------------------------------------------------
    /**
     * Creates today's favor request from someone who is around, asking for something from an open
     * shop.
     */
    public void offerFavor(boolean mandatory) {
        Phase phase = scheduler.getCurrentPhase(player);
        List<NPC> askers = new ArrayList<>();
        data.getLocals().stream().filter(n -> n.isAvailable(phase)).forEach(askers::add);
        List<Item> items = new ArrayList<>();
        for (Shop shop : world.getShops()) {
            if (shop.isAvailable(phase)) items.addAll(data.itemsSoldAt(shop.getSourceCode()));
        }
        pendingFavor =
                new FavorGenerator()
                        .generate(askers, items, getEventRoller(), mandatory)
                        .orElse(null);
        if (pendingFavor != null) {
            notifyObservers(
                    pendingFavor.requester().getName()
                            + " asks for a favor: "
                            + pendingFavor.requestedItem().getName());
        }
    }

    public Optional<FavorGenerator.FavorRequest> getPendingFavor() {
        return Optional.ofNullable(pendingFavor);
    }

    /** Forgets today's favor request. */
    public void clearPendingFavor() {
        pendingFavor = null;
    }

    // ---- simple state
    // ----------------------------------------------------------------------------------
    public GameData getData() {
        return data;
    }

    public Player getPlayer() {
        return player;
    }

    public FiestaPlan getPlan() {
        return plan;
    }

    public DayScheduler getScheduler() {
        return scheduler;
    }

    public PriceCalculator getPriceCalculator() {
        return priceCalculator;
    }

    public DeliveryQueue getDeliveryQueue() {
        return deliveryQueue;
    }

    public StarTable getStarTable() {
        return starTable;
    }

    public WorldMap getWorld() {
        return world;
    }

    public ToDoList getToDoList() {
        return toDoList;
    }

    public Place getCurrentPlace() {
        return currentPlace;
    }

    public void setCurrentPlace(Place currentPlace) {
        this.currentPlace = currentPlace;
    }

    public int getStoryPoints() {
        return storyPoints;
    }

    /** Adds (or subtracts) points for the story score. */
    public void addStoryPoints(int pts) {
        this.storyPoints += pts;
    }

    public int getMissedFavors() {
        return missedFavors;
    }

    /** Counts one missed favor (-3 each at scoring). */
    public void incrementMissedFavors() {
        this.missedFavors++;
    }

    public int getTotalApSpent() {
        return totalApSpent;
    }

    /** Adds to the total AP spent this game. */
    public void recordApSpent(int ap) {
        this.totalApSpent += ap;
    }

    public boolean isTalentCancelRisk() {
        return talentCancelRisk;
    }

    public void setTalentCancelRisk(boolean risk) {
        this.talentCancelRisk = risk;
    }

    public boolean isSleepRequested() {
        return sleepRequested;
    }

    public void setSleepRequested(boolean requested) {
        this.sleepRequested = requested;
    }

    /** True once the Perfectionist has used today's tray reroll. */
    public boolean isTrayRerollUsed() {
        return trayRerollUsed;
    }

    public void setTrayRerollUsed(boolean used) {
        this.trayRerollUsed = used;
    }

    // ---- saving ----
    // TODO(save-v2): today's pending favor is not saved; a mandatory favor is dropped if you load
    // mid-day.
    @Override
    public String toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("storyPoints", storyPoints);
        o.addProperty("missedFavors", missedFavors);
        o.addProperty("totalApSpent", totalApSpent);
        o.addProperty("talentCancelRisk", talentCancelRisk);
        o.addProperty("trayRerollUsed", trayRerollUsed);
        o.addProperty("place", currentPlace.getId());
        return GSON.toJson(o);
    }

    @Override
    public void fromJson(String json) {
        JsonObject o = GSON.fromJson(json, JsonObject.class);
        storyPoints = o.get("storyPoints").getAsInt();
        missedFavors = o.get("missedFavors").getAsInt();
        totalApSpent = o.get("totalApSpent").getAsInt();
        talentCancelRisk = o.get("talentCancelRisk").getAsBoolean();
        // Older saves have no reroll flag: treat that as "not used".
        trayRerollUsed = o.has("trayRerollUsed") && o.get("trayRerollUsed").getAsBoolean();
        String placeId = o.get("place").getAsString();
        currentPlace =
                world.getAllPlaces().stream()
                        .filter(p -> p.getId().equals(placeId))
                        .findFirst()
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Unknown place in save: " + placeId));
    }

    /**
     * The people you can talk to right now: townspeople at the Plaza, the priest at the Church, the
     * vendor in a shop, and only if they are around in the current part of the day.
     * TODO(local-artists): local artists are not offered yet.
     */
    public List<NPC> getNpcsHere() {
        Phase phase = scheduler.getCurrentPhase(player);
        List<NPC> candidates = new ArrayList<>(data.getLocals());
        candidates.add(data.getPriest());
        // The outsourced caterer (Tita Jo) is only reached by phone, so she is never "here".
        for (var vendor : data.getVendors()) {
            if (vendor.getShop() != com.handana.model.npcs.Vendor.Shop.OUTSOURCED) {
                candidates.add(vendor);
            }
        }
        List<NPC> here = new ArrayList<>();
        for (NPC npc : candidates) {
            if (npc.isFoundAt(currentPlace) && npc.isAvailable(phase)) {
                here.add(npc);
            }
        }
        return here;
    }
}
