package com.handana.scoring.components;

import com.handana.annotations.Author;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

/** 15 points if the church was contacted for the procession. */
@Author(name = "TBD", date = "2026-12-01")
public class ProcessionScore implements Evaluatable {
    public static final double MAX = 15.0;

    @Override
    public double evaluate(EvaluationInput input) {
        return input.plan().isChurchContacted() ? MAX : 0.0;
    }
}
