package com.handana.scoring.components;

import com.handana.annotations.Author;
import com.handana.model.items.Talent;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

/**
 * Pabitin 2, Karaoke 2, local artist ceil(d20/4) (1-5), celebrity the same doubled (2-10). Capped
 * at 15.
 */
@Author(name = "TBD", date = "2026-12-01")
public class EntertainmentScore implements Evaluatable {
    public static final double MAX = 15.0;

    @Override
    public double evaluate(EvaluationInput input) {
        double score = 0.0;
        if (input.plan().hasKind("Pabitin Materials")) score += 2.0;
        if (input.plan().hasKind("Karaoke")) score += 2.0;
        for (Talent t : input.plan().getTalents()) {
            int roll = input.talentRolls().getOrDefault(t.getName(), 0);
            double base = Math.ceil(roll / 4.0);
            score += t.isCelebrity() ? base * 2.0 : base;
        }
        return Math.min(MAX, score);
    }
}
