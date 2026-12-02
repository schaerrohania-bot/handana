package com.handana.scoring.core;

import com.handana.annotations.Author;
import com.handana.archetypes.Archetype;
import com.handana.model.npcs.NPC;
import com.handana.model.plan.FiestaPlan;

import java.util.List;
import java.util.Map;

/**
 * Everything scoring needs. Build it with {@link #create} so guest reactions are worked out once.
 * {@code talentRolls} maps a booked talent's name to its d20 roll.
 */
@Author(name = "TBD", date = "2026-12-01")
public record EvaluationInput(
        FiestaPlan plan,
        Archetype archetype,
        List<NPC> attendingGuests,
        int headcount,
        Map<String, Integer> talentRolls,
        int storyPoints,
        int missedFavors,
        int totalApSpent,
        List<GuestReaction> reactions) {
    /** Builds the input and works out every guest's reaction once. */
    public static EvaluationInput create(
            FiestaPlan plan,
            Archetype archetype,
            List<NPC> attendingGuests,
            int headcount,
            Map<String, Integer> talentRolls,
            int storyPoints,
            int missedFavors,
            int totalApSpent) {
        return new EvaluationInput(
                plan,
                archetype,
                List.copyOf(attendingGuests),
                headcount,
                Map.copyOf(talentRolls),
                storyPoints,
                missedFavors,
                totalApSpent,
                GuestReactions.analyze(plan, attendingGuests));
    }

    /** How many guests were served something they are allergic to. */
    public long allergicGuests() {
        return reactions.stream().filter(GuestReaction::allergic).count();
    }
}
