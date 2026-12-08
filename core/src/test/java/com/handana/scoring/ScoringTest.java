package com.handana.scoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.archetypes.Archetype;
import com.handana.archetypes.BaseGuy;
import com.handana.archetypes.PeoplePleaser;
import com.handana.archetypes.Perfectionist;
import com.handana.data.GameData;
import com.handana.model.items.Decoration;
import com.handana.model.npcs.NPC;
import com.handana.model.plan.FiestaPlan;
import com.handana.model.plan.QualityStar;
import com.handana.model.plan.Tray;
import com.handana.scoring.components.EntertainmentScore;
import com.handana.scoring.components.LikesScore;
import com.handana.scoring.components.StoryScore;
import com.handana.scoring.core.EvaluationInput;
import com.handana.scoring.core.ScoreCalculator;
import com.handana.scoring.core.ScoreResult;
import com.handana.scoring.penalties.AllergyPenalty;
import com.handana.scoring.penalties.ChurchPenalty;
import com.handana.scoring.penalties.DislikePenalty;
import com.handana.scoring.penalties.MissedFavorPenalty;
import com.handana.scoring.penalties.SeatPenalty;
import com.handana.scoring.penalties.UnfedPenalty;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

class ScoringTest {
    private final GameData data = TestData.get();

    private EvaluationInput input(
            FiestaPlan plan,
            Archetype a,
            List<NPC> guests,
            int headcount,
            Map<String, Integer> rolls,
            int story,
            int missed,
            int ap) {
        return EvaluationInput.create(plan, a, guests, headcount, rolls, story, missed, ap);
    }

    private void trays(FiestaPlan plan, String dish, int count) {
        for (int i = 0; i < count; i++)
            plan.addTray(new Tray(data.dish(dish), QualityStar.BRONZE, 1));
    }

    // ---- Likes
    // ------------------------------------------------------------------------------------------
    @Test
    void oneTrayCoversFiveGuestsWhoLikeThatDish() {
        // Mutya (child) and Mang Lito (adult) like Pork Barbeque; six fans, one tray = 5 favorites.
        NPC fan = data.getLocals().get(7);
        List<NPC> six = java.util.Collections.nCopies(6, fan);
        FiestaPlan plan = new FiestaPlan();
        trays(plan, "Pork Barbeque", 1);
        var in = input(plan, new BaseGuy(), six, 6, Map.of(), 0, 0, 10);
        assertEquals(5.0, new LikesScore().evaluate(in));
        trays(plan, "Pork Barbeque", 1);
        assertEquals(
                6.0,
                new LikesScore().evaluate(input(plan, new BaseGuy(), six, 6, Map.of(), 0, 0, 10)));
    }

    @Test
    void lechonIsAFavoriteForEveryGuestAndOneTrayCoversTen() {
        FiestaPlan plan = new FiestaPlan();
        trays(plan, "Lechon", 1);
        List<NPC> twelve =
                java.util.Collections.nCopies(
                        12, data.getLocals().get(9)); // Mang JM likes nothing here
        assertEquals(
                10.0,
                new LikesScore()
                        .evaluate(input(plan, new BaseGuy(), twelve, 12, Map.of(), 0, 0, 10)));
    }

    @Test
    void likesAreCappedAtForty() {
        FiestaPlan plan = new FiestaPlan();
        trays(plan, "Lechon", 10);
        List<NPC> many = java.util.Collections.nCopies(60, data.getLocals().get(9));
        assertEquals(
                40.0,
                new LikesScore()
                        .evaluate(input(plan, new BaseGuy(), many, 60, Map.of(), 0, 0, 10)));
    }

    @Test
    void onlyGuestsWhoAreComingCount() {
        FiestaPlan plan = new FiestaPlan();
        trays(plan, "Puto", 4);
        // Nobody is attending, so nothing is met even though Puto fans exist in town.
        assertEquals(
                0.0,
                new LikesScore()
                        .evaluate(input(plan, new BaseGuy(), List.of(), 25, Map.of(), 0, 0, 10)));
    }

    @Test
    void nonFoodFavoritesCountOncePerGuest() {
        FiestaPlan plan = new FiestaPlan();
        plan.addDecoration(data.decoration("Pabitin Materials", "D1"));
        NPC abigail = data.getLocals().get(3); // likes Spaghetti and Pabitin Materials
        var in =
                input(
                        plan,
                        new BaseGuy(),
                        java.util.Collections.nCopies(7, abigail),
                        7,
                        Map.of(),
                        0,
                        0,
                        10);
        assertEquals(7.0, new LikesScore().evaluate(in));
    }

    // ---- Penalties
    // --------------------------------------------------------------------------------------
    @Test
    void allergyPenaltyIsFivePerAllergicGuest() {
        FiestaPlan plan = new FiestaPlan();
        trays(plan, "Pancit Bihon", 1); // soy + shellfish
        NPC tomas = data.getLocals().get(0); // shellfish allergy
        var in = input(plan, new BaseGuy(), List.of(tomas, tomas), 2, Map.of(), 0, 0, 10);
        assertEquals(-10.0, new AllergyPenalty().evaluate(in));
        assertEquals(2, in.allergicGuests());
    }

    @Test
    void dislikePenaltyIsTwoPerDislikeMet() {
        FiestaPlan plan = new FiestaPlan();
        trays(plan, "Ice Cream", 1);
        NPC tomas = data.getLocals().get(0); // dislikes Ice Cream and Karaoke
        var in = input(plan, new BaseGuy(), List.of(tomas), 1, Map.of(), 0, 0, 10);
        assertEquals(-2.0, new DislikePenalty().evaluate(in));
    }

    @Test
    void seatUnfedChurchAndFavorPenalties() {
        FiestaPlan plan = new FiestaPlan();
        var in = input(plan, new BaseGuy(), List.of(), 20, Map.of(), 0, 2, 10);
        assertEquals(-10.0, new SeatPenalty().evaluate(in));
        assertEquals(-10.0, new UnfedPenalty().evaluate(in));
        assertEquals(-15.0, new ChurchPenalty().evaluate(in));
        assertEquals(-6.0, new MissedFavorPenalty().evaluate(in));
    }

    @Test
    void peoplePleaserHalvesViolationsButNotChurchOrMissedFavors() {
        FiestaPlan plan = new FiestaPlan();
        var in = input(plan, new PeoplePleaser(), List.of(), 20, Map.of(), 0, 2, 10);
        assertEquals(-5.0, new SeatPenalty().evaluate(in));
        assertEquals(-5.0, new UnfedPenalty().evaluate(in));
        assertEquals(-15.0, new ChurchPenalty().evaluate(in));
        assertEquals(-6.0, new MissedFavorPenalty().evaluate(in));
    }

    // ---- Entertainment & story
    // --------------------------------------------------------------------------
    @Test
    void talentScoreIsD20DividedByFourRoundedUpAndCelebrityDoubles() {
        FiestaPlan plan = new FiestaPlan();
        plan.addTalent(data.talent("Local Artist"));
        assertEquals(
                5.0,
                new EntertainmentScore()
                        .evaluate(
                                input(
                                        plan,
                                        new BaseGuy(),
                                        List.of(),
                                        1,
                                        Map.of("Local Artist", 17),
                                        0,
                                        0,
                                        1)));
        plan.addTalent(data.talent("Celebrity"));
        assertEquals(
                1.0 + 4.0,
                new EntertainmentScore()
                        .evaluate(
                                input(
                                        plan,
                                        new BaseGuy(),
                                        List.of(),
                                        1,
                                        Map.of("Local Artist", 1, "Celebrity", 8),
                                        0,
                                        0,
                                        1)));
    }

    @Test
    void eachTalentUsesItsOwnRoll() {
        FiestaPlan plan = new FiestaPlan();
        plan.addTalent(data.talent("Local Artist"));
        plan.addTalent(data.talent("Celebrity"));
        double s =
                new EntertainmentScore()
                        .evaluate(
                                input(
                                        plan,
                                        new BaseGuy(),
                                        List.of(),
                                        1,
                                        Map.of("Local Artist", 20, "Celebrity", 4),
                                        0,
                                        0,
                                        1));
        assertEquals(5.0 + 2.0, s);
    }

    @Test
    void entertainmentIsCappedAtFifteen() {
        FiestaPlan plan = new FiestaPlan();
        plan.addTalent(data.talent("Local Artist"));
        plan.addTalent(data.talent("Celebrity"));
        plan.addDecoration(data.decoration("Pabitin Materials", "D1"));
        plan.addDecoration(data.decoration("Karaoke", "D1"));
        assertEquals(
                15.0,
                new EntertainmentScore()
                        .evaluate(
                                input(
                                        plan,
                                        new BaseGuy(),
                                        List.of(),
                                        1,
                                        Map.of("Local Artist", 20, "Celebrity", 20),
                                        0,
                                        0,
                                        1)));
    }

    @Test
    void candidateBannerPenaltyIsNotClampedAwayByStoryScore() {
        var in = input(new FiestaPlan(), new BaseGuy(), List.of(), 1, Map.of(), -6, 0, 1);
        assertEquals(-6.0, new StoryScore().evaluate(in));
    }

    // ---- Calculator
    // -------------------------------------------------------------------------------------
    @Test
    void perfectionistMultiplierSkipsLikesAndAppliesBeforePenalties() {
        FiestaPlan plan = new FiestaPlan();
        plan.setChurchContacted(true);
        trays(plan, "Lechon", 1);
        NPC guest = data.getLocals().get(9);
        var in = input(plan, new Perfectionist(), List.of(guest), 1, Map.of(), 0, 0, 5);
        ScoreResult r = new ScoreCalculator().calculate(in);
        assertEquals(15.0 * 1.3, r.getBreakdown().get("ProcessionScore"), 1e-9);
        assertEquals(1.0, r.getBreakdown().get("LikesScore"), 1e-9); // not multiplied
    }

    @Test
    void totalIsClampedToZeroAndOneHundredAndRounded() {
        ScoreResult low =
                new ScoreCalculator()
                        .calculate(
                                input(
                                        new FiestaPlan(),
                                        new BaseGuy(),
                                        List.of(),
                                        80,
                                        Map.of(),
                                        0,
                                        5,
                                        10));
        assertEquals(0.0, low.getTotalScore());

        FiestaPlan rich = new FiestaPlan();
        rich.setChurchContacted(true);
        trays(rich, "Lechon", 12);
        for (Decoration d : data.getDecorations())
            if (d.getSource().equals("D2")) rich.addDecoration(d);
        rich.addTalent(data.talent("Celebrity"));
        ScoreResult high =
                new ScoreCalculator()
                        .calculate(
                                input(
                                        rich,
                                        new Perfectionist(),
                                        data.getLocals().stream().map(n -> (NPC) n).toList(),
                                        20,
                                        Map.of("Celebrity", 20),
                                        10,
                                        0,
                                        50));
        assertTrue(high.getTotalScore() <= 100.0);
        assertEquals(Math.rint(high.getTotalScore()), high.getTotalScore());
    }

    @Test
    void resultReportsAllergicGuestsAndLechonOnly() {
        FiestaPlan plan = new FiestaPlan();
        trays(plan, "Lechon", 2);
        ScoreResult r =
                new ScoreCalculator()
                        .calculate(input(plan, new BaseGuy(), List.of(), 10, Map.of(), 0, 0, 3));
        assertTrue(r.isLechonOnly());
        assertEquals(0, r.getAllergicGuestsAffected());
        assertEquals(3, r.getTotalApSpent());
    }

    @Test
    void builtResultCannotBeChanged() {
        ScoreResult r =
                new ScoreCalculator()
                        .calculate(
                                input(
                                        new FiestaPlan(),
                                        new BaseGuy(),
                                        List.of(),
                                        1,
                                        Map.of(),
                                        0,
                                        0,
                                        1));
        assertThrows(UnsupportedOperationException.class, () -> r.getBreakdown().put("x", 1.0));
        ScoreResult withEnding = r.toBuilder().endingId("BAD").build();
        assertEquals("", r.getEndingId());
        assertEquals("BAD", withEnding.getEndingId());
        assertEquals(r.getTotalScore(), withEnding.getTotalScore());
    }
}
