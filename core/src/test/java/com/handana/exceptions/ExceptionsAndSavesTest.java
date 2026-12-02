package com.handana.exceptions;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.actions.BuyAction;
import com.handana.actions.MoveAction;
import com.handana.annotations.Author;
import com.handana.archetypes.BaseGuy;
import com.handana.archetypes.Perfectionist;
import com.handana.engine.core.GameEngine;
import com.handana.engine.dice.FixedRoller;
import com.handana.engine.persistence.SaveManager;
import com.handana.model.player.Player;
import com.handana.scoring.core.ScoreCalculator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

class ExceptionsAndSavesTest {
    @TempDir Path tmp;

    @Test
    void insufficientApCarriesTheExactMissingAmount() {
        Player p = new Player("Sam", new BaseGuy());
        p.refreshAp(10);
        InsufficientApException ex =
                assertThrows(InsufficientApException.class, () -> p.spendAp(15));
        assertEquals(5, ex.getMissingAp());
        assertEquals(10, p.getAp(), "a failed spend must not change AP");
    }

    @Test
    void negativeCostsAreRejected() {
        Player p = new Player("Sam", new BaseGuy());
        p.refreshAp(10);
        assertThrows(IllegalArgumentException.class, () -> p.spendAp(-1));
    }

    @Test
    void closedShopRefusesWithoutTakingAp() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(new FixedRoller(3));
        e.beginDay();
        var world = e.getContext().getWorld();
        e.executeAction(new MoveAction(world.getPlaza()));
        e.executeAction(new MoveAction(world.getGrocery()));
        world.getGrocery().setClosedForDay(true);
        int before = e.getContext().getPlayer().getAp();
        var spaghetti = TestData.get().dish("Spaghetti");
        PlaceClosedException ex =
                assertThrows(
                        PlaceClosedException.class,
                        () -> e.executeAction(new BuyAction(spaghetti)));
        assertEquals("Grocery Store", ex.getPlaceName());
        assertEquals(before, e.getContext().getPlayer().getAp());
    }

    @Test
    void saveRoundTripRestoresTheGame() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.startNewGame(new Perfectionist());
        e.getContext().useRoller(new FixedRoller(3));
        e.beginDay();
        var world = e.getContext().getWorld();
        e.executeAction(new MoveAction(world.getPlaza()));
        e.executeAction(new MoveAction(world.getGrocery()));
        e.executeAction(new BuyAction(TestData.get().dish("Spaghetti")));
        e.getContext().getPlan().inviteGuest(TestData.get().getNonLocals().get(0));
        File f = tmp.resolve("save.txt").toFile();
        e.save(f);

        GameEngine loaded = new GameEngine(TestData.get());
        loaded.loadOrFallback(f);
        assertEquals("Save loaded.", loaded.getLastSystemMessage());
        assertEquals("PERFECTIONIST", loaded.getContext().getPlayer().getArchetype().getKey());
        assertEquals(e.getContext().getPlayer().getAp(), loaded.getContext().getPlayer().getAp());
        assertEquals(1, loaded.getContext().getPlan().getTrays().size());
        assertEquals(
                "Tita Marisol", loaded.getContext().getPlan().getInvitedGuests().get(0).getName());
        assertEquals("grocery_store", loaded.getContext().getCurrentPlace().getId());
        assertEquals(e.getContext().getTotalApSpent(), loaded.getContext().getTotalApSpent());
    }

    @Test
    void corruptedSaveThrowsAndEngineFallsBackToANewGame() throws Exception {
        File bad = tmp.resolve("bad.txt").toFile();
        Files.writeString(bad.toPath(), "this is not json\n");
        SaveManager sm = new SaveManager();
        assertThrows(CorruptedSaveException.class, () -> sm.readArchetypeKey(bad));
        assertThrows(
                CorruptedSaveException.class, () -> sm.load(bad, new Player("x", new BaseGuy())));
        assertThrows(
                CorruptedSaveException.class, () -> sm.load(new File(tmp.toFile(), "missing.txt")));

        GameEngine e = new GameEngine(TestData.get());
        e.loadOrFallback(bad);
        assertEquals("Save file corrupted. Started a new game.", e.getLastSystemMessage());
        assertEquals(1, e.getContext().getPlayer().getCurrentDay());
    }

    @Test
    void truncatedSaveIsCorruptedToo() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        File f = tmp.resolve("half.txt").toFile();
        e.save(f);
        var lines = Files.readAllLines(f.toPath());
        Files.write(f.toPath(), lines.subList(0, 2));
        GameEngine other = new GameEngine(TestData.get());
        other.loadOrFallback(f);
        assertTrue(other.getLastSystemMessage().contains("corrupted"));
    }

    @Test
    void repeatedAuthorEntriesAreReadThroughTheContainer() {
        Author[] authors = ScoreCalculator.class.getAnnotationsByType(Author.class);
        assertTrue(authors.length >= 2);
        assertEquals(
                authors.length,
                ScoreCalculator.class
                        .getAnnotation(com.handana.annotations.Authors.class)
                        .value()
                        .length);
        assertArrayEquals(
                authors,
                ScoreCalculator.class.getAnnotation(com.handana.annotations.Authors.class).value());
    }
}
