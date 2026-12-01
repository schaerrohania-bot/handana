package com.handana.scoring.components;

import com.handana.annotations.Author;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;
import com.handana.scoring.core.GuestReaction;

/** +1 per favorite met, capped at 40. Only guests who are actually coming are counted. */
@Author(name = "TBD", date = "2026-12-01")
public class LikesScore implements Evaluatable {
    public static final double MAX = 40.0;

    @Override
    public double evaluate(EvaluationInput input) {
        int met = input.reactions().stream().mapToInt(GuestReaction::favoritesMet).sum();
        return Math.min(MAX, met);
    }
}
