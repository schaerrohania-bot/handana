package com.handana.scoring.core;

import com.handana.annotations.Author;
import com.handana.model.npcs.NPC;

/** How one named guest feels about the fiesta. Also drives the reaction dialogue on fiesta day. */
@Author(name = "TBD", date = "2026-12-01")
public record GuestReaction(
        NPC guest,
        int favoritesMet,
        int dislikesMet,
        boolean allergic,
        boolean seated,
        boolean fed) {}
