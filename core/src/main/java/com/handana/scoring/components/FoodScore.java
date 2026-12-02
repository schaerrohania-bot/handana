package com.handana.scoring.components;

import com.handana.annotations.Author;
import com.handana.model.plan.Tray;
import com.handana.scoring.core.Evaluatable;
import com.handana.scoring.core.EvaluationInput;

import java.util.List;
import java.util.stream.Collectors;

/** Up to 10 for variety (+2 per unique dish) and up to 10 for quality (average star / 3 * 10). */
@Author(name = "TBD", date = "2026-12-01")
public class FoodScore implements Evaluatable {
    @Override
    public double evaluate(EvaluationInput input) {
        List<Tray> trays = input.plan().getTrays();
        if (trays.isEmpty()) return 0.0;
        long unique =
                trays.stream().map(t -> t.getDish().getName()).collect(Collectors.toSet()).size();
        double variety = Math.min(10.0, unique * 2.0);
        double avgStars =
                trays.stream().mapToInt(t -> t.getStar().getValue()).average().orElse(0.0);
        double quality = Math.max(0.0, Math.min(10.0, (avgStars / 3.0) * 10.0));
        return variety + quality;
    }
}
