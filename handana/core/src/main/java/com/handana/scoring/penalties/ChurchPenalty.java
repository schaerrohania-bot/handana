package com.handana.scoring.penalties;

import com.handana.annotations.Author;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

/** -15 if the church was never contacted. Never halved by the People Pleaser. */
@Author(name = "TBD", date = "2026-12-01")
public class ChurchPenalty implements Evaluatable {
    @Override
    public double evaluate(EvaluationInput input) {
        return input.plan().isChurchContacted() ? 0.0 : -15.0;
    }
}
