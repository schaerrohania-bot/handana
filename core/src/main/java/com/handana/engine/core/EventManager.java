package com.handana.engine.core;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;
import com.handana.events.base.DailyEvent;
import com.handana.events.base.GameEvent;
import com.handana.events.base.GuaranteedEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Rolls the daily event (30% chance), and picks the guaranteed event for the middle of the week.
 */
@Author(name = "TBD", date = "2026-12-01")
public class EventManager {
    private final int dailyChancePercent;
    private final List<DailyEvent> dailyPool = new ArrayList<>();
    private final List<GuaranteedEvent> guaranteedPool = new ArrayList<>();

    public EventManager(int dailyChancePercent) {
        this.dailyChancePercent = dailyChancePercent;
    }

    /** Adds an event to the daily pool. */
    public void registerDaily(DailyEvent event) {
        dailyPool.add(event);
    }

    /** Adds an event to the mid-week pool. */
    public void registerGuaranteed(GuaranteedEvent event) {
        guaranteedPool.add(event);
    }

    /**
     * The middle day: day 4 of 7. Procrastinator (5 days) gets day 3, Efficient (8 days) gets day
     * 4.
     */
    public static int guaranteedDay(int totalDays) {
        return (totalDays + 1) / 2;
    }

    /**
     * On the guaranteed day exactly one guaranteed event happens (no extra daily roll that day). On
     * other days there is a {@code dailyChancePercent}% chance of one daily event.
     */
    public Optional<GameEvent> rollDayEvent(int day, int totalDays, Roller roller) {
        if (day == guaranteedDay(totalDays) && !guaranteedPool.isEmpty()) {
            return Optional.of(guaranteedPool.get(roller.roll(guaranteedPool.size()) - 1));
        }
        if (!dailyPool.isEmpty() && roller.roll(100) <= dailyChancePercent) {
            return Optional.of(dailyPool.get(roller.roll(dailyPool.size()) - 1));
        }
        return Optional.empty();
    }
}
