package com.handana.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.archetypes.BaseGuy;
import com.handana.archetypes.Efficient;
import com.handana.engine.dice.FixedRoller;
import com.handana.engine.time.DayScheduler;
import com.handana.engine.time.Phase;
import com.handana.model.player.Player;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ApAndPhaseTest {
    @ParameterizedTest
    @CsvSource({"1,40", "2,40", "3,50", "4,50", "5,60", "6,60"})
    void wakeUpTable(int roll, int expectedAp) {
        Player p = new Player("Sam", new BaseGuy());
        assertEquals(expectedAp, new DayScheduler().startDay(p, new FixedRoller(roll)));
    }

    @Test
    void phaseBoundariesAtSixtyAp() throws Exception {
        DayScheduler s = new DayScheduler();
        Player p = new Player("Sam", new BaseGuy());
        s.startDay(p, new FixedRoller(6));
        assertEquals(Phase.MORNING, s.getCurrentPhase(p));
        p.spendAp(19);
        assertEquals(Phase.MORNING, s.getCurrentPhase(p));
        p.spendAp(1);
        assertEquals(Phase.NOON, s.getCurrentPhase(p));
        p.spendAp(20);
        assertEquals(Phase.NIGHT, s.getCurrentPhase(p));
    }

    @Test
    void efficientBurnoutLosesTenEachDayAndIgnoresTheRoll() {
        DayScheduler s = new DayScheduler();
        Player p = new Player("Nina", new Efficient());
        assertEquals(90, s.startDay(p, new FixedRoller(1)));
        p.advanceDay();
        assertEquals(80, s.startDay(p, new FixedRoller(6)));
        for (int i = 0; i < 6; i++) p.advanceDay();
        assertTrue(s.startDay(p, new FixedRoller(1)) > 0, "day 8 must still have positive AP");
    }

    @Test
    void queuedPenaltyReducesNextDayOnlyOnce() {
        DayScheduler s = new DayScheduler();
        Player p = new Player("Sam", new BaseGuy());
        s.queueApPenalty(20);
        assertEquals(30, s.startDay(p, new FixedRoller(3)));
        assertEquals(50, s.startDay(p, new FixedRoller(3)));
    }

    @Test
    void powerOutageEndsTheDayWhenNightStarts() throws Exception {
        DayScheduler s = new DayScheduler();
        Player p = new Player("Sam", new BaseGuy());
        s.startDay(p, new FixedRoller(3));
        s.setForceEndAfterNoon(true);
        p.spendAp(20);
        assertFalse(s.isDayOver(p));
        p.spendAp(14);
        assertTrue(s.isDayOver(p));
    }

    @Test
    void donationKeepsPhaseProgressSensible() throws Exception {
        DayScheduler s = new DayScheduler();
        Player p = new Player("Sam", new BaseGuy());
        s.startDay(p, new FixedRoller(3));
        p.spendAp(10);
        p.grantAp(30);
        assertEquals(70, p.getAp());
        assertEquals(80, p.getMaxDailyAp());
    }
}
