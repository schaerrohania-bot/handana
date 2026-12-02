package com.handana.scoring.components;

import com.handana.annotations.Author;
import com.handana.model.items.Decoration;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

import java.util.stream.Collectors;

/**
 * Up to 5 for seating (share of the headcount seated) and up to 10 for decorations (+2 per kind).
 */
@Author(name = "TBD", date = "2026-12-01")
public class SeatingDecoScore implements Evaluatable {
    @Override
    public double evaluate(EvaluationInput input) {
        int seats = input.plan().totalSeats();
        double ratio =
                input.headcount() == 0 ? 1.0 : Math.min(1.0, (double) seats / input.headcount());
        long kinds =
                input.plan().getDecorations().stream()
                        .filter(Decoration::isCountsAsKind)
                        .map(d -> d.getName().toLowerCase())
                        .collect(Collectors.toSet())
                        .size();
        return ratio * 5.0 + Math.min(10.0, kinds * 2.0);
    }
}
