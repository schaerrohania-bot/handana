package com.handana.model.player;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.handana.annotations.Author;
import com.handana.annotations.NonNegative;
import com.handana.archetypes.Archetype;
import com.handana.engine.contracts.Savable;
import com.handana.exceptions.InsufficientApException;

/**
 * The player: archetype, current day and AP. AP only changes through spendAp, refreshAp and
 * grantAp.
 */
@Author(name = "TBD", date = "2026-12-01")
public class Player implements Savable {
    private static final Gson GSON = new Gson();

    private final String name;
    private final Archetype archetype;
    private int currentDay = 1;
    private int ap;
    private int maxDailyAp;

    public Player(String name, Archetype archetype) {
        this.name = name;
        this.archetype = archetype;
    }

    /** Starts a new day with a fresh AP pool. Unused AP does not carry over. */
    public void refreshAp(int newAp) {
        this.ap = Math.max(0, newAp);
        this.maxDailyAp = this.ap;
    }

    /** Extra AP in the middle of a day (Random Donation). Keeps the day's phase progress honest. */
    public void grantAp(@NonNegative int bonus) {
        if (bonus < 0) throw new IllegalArgumentException("Bonus AP cannot be negative: " + bonus);
        this.ap += bonus;
        this.maxDailyAp += bonus;
    }

    /** Spends AP, or throws with the exact amount missing. */
    public void spendAp(@NonNegative int cost) throws InsufficientApException {
        if (cost < 0) {
            throw new IllegalArgumentException("AP cost cannot be negative: " + cost);
        }
        if (cost > ap) {
            throw new InsufficientApException(cost - ap);
        }
        ap -= cost;
    }

    /** Moves to the next day. */
    public void advanceDay() {
        currentDay++;
    }

    public String getName() {
        return name;
    }

    public Archetype getArchetype() {
        return archetype;
    }

    public int getCurrentDay() {
        return currentDay;
    }

    public int getAp() {
        return ap;
    }

    public int getMaxDailyAp() {
        return maxDailyAp;
    }

    @Override
    public String toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("name", name);
        o.addProperty("archetype", archetype.getKey());
        o.addProperty("day", currentDay);
        o.addProperty("ap", ap);
        o.addProperty("maxDailyAp", maxDailyAp);
        return GSON.toJson(o);
    }

    @Override
    public void fromJson(String json) {
        JsonObject o = GSON.fromJson(json, JsonObject.class);
        if (!archetype.getKey().equals(o.get("archetype").getAsString())) {
            throw new IllegalArgumentException("Save belongs to a different archetype");
        }
        currentDay = o.get("day").getAsInt();
        ap = o.get("ap").getAsInt();
        maxDailyAp = o.get("maxDailyAp").getAsInt();
    }
}
