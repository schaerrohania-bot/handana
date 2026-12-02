package com.handana.model.npcs;

import com.handana.annotations.Author;

import java.util.Collections;
import java.util.List;

/** One NPC's favorites, dislikes and allergies. */
@Author(name = "TBD", date = "2026-12-01")
public class PreferenceProfile {
    public static final PreferenceProfile NONE = new PreferenceProfile(null, null, null);

    private final List<String> favorites;
    private final List<String> dislikes;
    private final List<String> allergies;

    public PreferenceProfile(
            List<String> favorites, List<String> dislikes, List<String> allergies) {
        this.favorites = favorites == null ? Collections.emptyList() : List.copyOf(favorites);
        this.dislikes = dislikes == null ? Collections.emptyList() : List.copyOf(dislikes);
        this.allergies = allergies == null ? Collections.emptyList() : List.copyOf(allergies);
    }

    public List<String> getFavorites() {
        return favorites;
    }

    public List<String> getDislikes() {
        return dislikes;
    }

    public List<String> getAllergies() {
        return allergies;
    }
}
