package com.handana.scoring.penalties;

import com.handana.annotations.Author;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;
import com.handana.scoring.core.GuestReaction;

/** -2 per dislike met. */
@Author(name = "TBD", date = "2026-12-01")
public class DislikePenalty implements Evaluatable {
    @Override
    public double evaluate(EvaluationInput input) {
        int dislikes = input.reactions().stream().mapToInt(GuestReaction::dislikesMet).sum();
        return -2.0 * dislikes * input.archetype().getViolationMultiplier();
    }
}
