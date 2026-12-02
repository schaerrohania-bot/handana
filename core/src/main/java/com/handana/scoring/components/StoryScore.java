package com.handana.scoring.components;

import com.handana.annotations.Author;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

/**
 * Up to 10 from story choices. It can go negative (a candidate's banner costs 6), the final total
 * is clamped.
 */
@Author(name = "TBD", date = "2026-12-01")
public class StoryScore implements Evaluatable {
    public static final double MAX = 10.0;

    @Override
    public double evaluate(EvaluationInput input) {
        return Math.min(MAX, input.storyPoints());
    }
}
