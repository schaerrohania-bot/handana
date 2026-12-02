package com.handana.engine.time;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;
import com.handana.engine.contracts.Savable;
import com.handana.model.player.Player;

/**
 * Rolls the wake-up, sets the day's AP, works out the current phase, and says when the day is over.
 */
@Author(name = "TBD", date = "2026-12-01")
public class DayScheduler implements Savable {
    private static final Gson GSON = new Gson();

    private boolean forceEndAfterNoon;
    private int pendingApPenalty;

    /**
     * Rolls the wake-up d6 and sets today's AP (minus any queued penalty such as Bagyo cleanup).
     */
    public int startDay(Player player, Roller roller) {
        forceEndAfterNoon = false;
        int roll = roller.roll(6);
        int ap =
                Math.max(
                        0,
                        player.getArchetype().dailyAp(player.getCurrentDay(), roll)
                                - pendingApPenalty);
        pendingApPenalty = 0;
        player.refreshAp(ap);
        return ap;
    }

    /** Morning is the first third of the day's AP, noon the second third, night the last third. */
    public Phase getCurrentPhase(Player player) {
        int maxAp = player.getMaxDailyAp();
        if (maxAp <= 0) return Phase.NIGHT;
        double ratio = (double) (maxAp - player.getAp()) / maxAp;
        if (ratio < 1.0 / 3.0) return Phase.MORNING;
        if (ratio < 2.0 / 3.0) return Phase.NOON;
        return Phase.NIGHT;
    }

    public void setForceEndAfterNoon(boolean force) {
        this.forceEndAfterNoon = force;
    }

    /** The next day starts with this much less AP (Bagyo cleanup). */
    public void queueApPenalty(int ap) {
        this.pendingApPenalty += Math.max(0, ap);
    }

    public int getPendingApPenalty() {
        return pendingApPenalty;
    }

    public boolean isDayOver(Player player) {
        if (player.getAp() <= 0) return true;
        return forceEndAfterNoon && getCurrentPhase(player) == Phase.NIGHT;
    }

    @Override
    public String toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("forceEndAfterNoon", forceEndAfterNoon);
        o.addProperty("pendingApPenalty", pendingApPenalty);
        return GSON.toJson(o);
    }

    @Override
    public void fromJson(String json) {
        JsonObject o = GSON.fromJson(json, JsonObject.class);
        forceEndAfterNoon = o.get("forceEndAfterNoon").getAsBoolean();
        pendingApPenalty = o.get("pendingApPenalty").getAsInt();
    }
}
