package com.handana.scoring.core;

import com.handana.annotations.Author;
import com.handana.model.npcs.NPC;
import com.handana.model.plan.FiestaPlan;
import com.handana.model.plan.Tray;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Works out every guest's reaction once, so likes, dislikes and allergies are counted by the same
 * rules (design doc 1.8). Food: one tray counts as a favorite (or a dislike) for up to 5 guests,
 * Lechon for 10 and for every guest. Everything else counts once per guest. Seat/fed flags are by
 * order of arrival and only drive dialogue; the penalties use the full headcount.
 */
@Author(name = "TBD", date = "2026-12-01")
public final class GuestReactions {
    private GuestReactions() {}

    /**
     * Works out what each guest likes, dislikes, is allergic to, and whether they got a seat and
     * food.
     */
    public static List<GuestReaction> analyze(FiestaPlan plan, List<NPC> guests) {
        Map<String, Integer> likePool = new HashMap<>();
        Map<String, Integer> dislikePool = new HashMap<>();
        int crowdFavoritePool = 0;
        Set<String> allergens = new HashSet<>();
        for (Tray t : plan.getTrays()) {
            allergens.addAll(t.getDish().getAllergens());
            if (t.getDish().isCrowdFavorite()) {
                crowdFavoritePool += t.getCoverage();
            } else {
                likePool.merge(t.getDish().getName(), t.getCoverage(), Integer::sum);
                dislikePool.merge(t.getDish().getName(), t.getCoverage(), Integer::sum);
            }
        }
        int seats = plan.totalSeats();
        int portions = plan.totalPortions();

        List<GuestReaction> out = new ArrayList<>();
        int index = 0;
        for (NPC guest : guests) {
            int favorites = 0;
            int dislikes = 0;
            if (crowdFavoritePool > 0) {
                crowdFavoritePool--;
                favorites++;
            }
            for (String fav : guest.getPreferences().getFavorites()) {
                if (likePool.getOrDefault(fav, 0) > 0) {
                    likePool.merge(fav, -1, Integer::sum);
                    favorites++;
                } else if (plan.hasKind(fav)) {
                    favorites++;
                }
            }
            for (String dis : guest.getPreferences().getDislikes()) {
                if (dislikePool.getOrDefault(dis, 0) > 0) {
                    dislikePool.merge(dis, -1, Integer::sum);
                    dislikes++;
                } else if (plan.hasKind(dis)) {
                    dislikes++;
                }
            }
            boolean allergic =
                    guest.getPreferences().getAllergies().stream().anyMatch(allergens::contains);
            out.add(
                    new GuestReaction(
                            guest, favorites, dislikes, allergic, index < seats, index < portions));
            index++;
        }
        return out;
    }
}
