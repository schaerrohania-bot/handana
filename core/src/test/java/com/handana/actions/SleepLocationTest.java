package com.handana.actions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.engine.core.GameEngine;
import com.handana.engine.dice.FixedRoller;

import org.junit.jupiter.api.Test;

class SleepLocationTest {

    @Test
    void sleepOnlyWorksAtHome() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(new FixedRoller(3));
        e.beginDay();
        var w = e.getContext().getWorld();

        // Starting place is Home: sleeping is allowed.
        assertTrue(new SleepAction().canDo(e.getContext()));

        // Away from home: sleeping is refused.
        e.executeAction(new MoveAction(w.getPlaza()));
        assertFalse(new SleepAction().canDo(e.getContext()));
        e.executeAction(new MoveAction(w.getHome()));
        assertTrue(new SleepAction().canDo(e.getContext()));
    }

    @Test
    void contactChurchOnlyInsideTheChurch() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(new FixedRoller(3));
        e.beginDay();
        var w = e.getContext().getWorld();
        e.executeAction(new MoveAction(w.getPlaza()));
        assertFalse(new ContactChurchAction().canDo(e.getContext()));
        e.executeAction(new MoveAction(w.getChurch()));
        assertTrue(new ContactChurchAction().canDo(e.getContext()));
    }
}
