package com.handana.scoring.penalties;

import com.handana.annotations.Author;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

/** -5 per allergic guest who is served their allergen. */
@Author(name = "TBD", date = "2026-12-01")
public class AllergyPenalty implements Evaluatable {
    @Override
    public double evaluate(EvaluationInput input) {
        return -5.0 * input.allergicGuests() * input.archetype().getViolationMultiplier();
    }
}
