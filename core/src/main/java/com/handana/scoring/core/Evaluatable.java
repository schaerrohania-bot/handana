package com.handana.scoring.core;

import com.handana.annotations.Author;

/** One score component or penalty (Composite pattern): returns the points it contributes. */
@Author(name = "TBD", date = "2026-12-01")
@FunctionalInterface
public interface Evaluatable {
    double evaluate(EvaluationInput input);

    /** Name shown in the score breakdown. */
    default String label() {
        return getClass().getSimpleName();
    }
}
