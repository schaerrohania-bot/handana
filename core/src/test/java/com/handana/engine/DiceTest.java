package com.handana.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.archetypes.Idgaf;
import com.handana.engine.contracts.Roller;
import com.handana.engine.dice.BestOfTwoRoller;
import com.handana.engine.dice.NormalRoller;
import com.handana.model.npcs.Local;
import com.handana.model.npcs.NPC;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

class DiceTest {
    @Test
    void bestOfTwoKeepsTheHigherResult() {
        Deque<Integer> values = new ArrayDeque<>(List.of(3, 17));
        Roller scripted = sides -> values.pop(); // a one-line lambda roller
        assertEquals(17, new BestOfTwoRoller(scripted).roll(20));
    }

    @Test
    void normalRollerStaysInRange() {
        Roller r = new NormalRoller();
        for (int i = 0; i < 500; i++) {
            int v = r.roll(6);
            assertTrue(v >= 1 && v <= 6);
        }
    }

    @Test
    void idgafGetsTheUselessAskAroundLine() {
        NPC tomas = TestData.get().getLocals().get(0);
        var lines =
                TestData.get()
                        .getDialogue()
                        .askAround(tomas, new Idgaf().isBlindToPreferences(), sides -> 1);
        assertEquals(List.of("Ayos lang ako sa kahit ano!"), lines);
    }

    @Test
    void normalPlayerLearnsTheAllergy() {
        Local tomas = TestData.get().getLocals().get(0); // Mang Tomas, elder, allergic to shellfish
        var lines = TestData.get().getDialogue().askAround(tomas, false, sides -> 1);
        assertTrue(lines.stream().anyMatch(l -> l.contains("Shellfish")));
    }

    @Test
    void archetypeReusesItsRoller() {
        Idgaf a = new Idgaf();
        assertEquals(a.getRoller(), a.getRoller());
    }
}
