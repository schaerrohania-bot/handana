package com.handana.scoring.core;

import com.handana.annotations.Author;
import com.handana.scoring.components.EntertainmentScore;
import com.handana.scoring.components.FoodScore;
import com.handana.scoring.components.LikesScore;
import com.handana.scoring.components.ProcessionScore;
import com.handana.scoring.components.SeatingDecoScore;
import com.handana.scoring.components.StoryScore;
import com.handana.scoring.penalties.AllergyPenalty;
import com.handana.scoring.penalties.ChurchPenalty;
import com.handana.scoring.penalties.DislikePenalty;
import com.handana.scoring.penalties.MissedFavorPenalty;
import com.handana.scoring.penalties.SeatPenalty;
import com.handana.scoring.penalties.UnfedPenalty;

import java.util.List;

/**
 * Adds up every component and penalty (Composite). The archetype's score multiplier applies to
 * every component except Likes, before penalties. The total is clamped to 0-100 and rounded to a
 * whole number, so the number the player sees is the number the ending ranges use.
 */
@Author(name = "TBD", date = "2026-12-01")
@Author(name = "TBD 2", date = "2026-12-01")
public class ScoreCalculator {
    private final List<Evaluatable> components =
            List.of(
                    new ProcessionScore(),
                    new FoodScore(),
                    new SeatingDecoScore(),
                    new EntertainmentScore(),
                    new LikesScore(),
                    new StoryScore());

    private final List<Evaluatable> penalties =
            List.of(
                    new ChurchPenalty(),
                    new AllergyPenalty(),
                    new DislikePenalty(),
                    new SeatPenalty(),
                    new UnfedPenalty(),
                    new MissedFavorPenalty());

    /** Adds every component and penalty, applies the archetype bonus, clamps to 0-100. */
    public ScoreResult calculate(EvaluationInput input) {
        ScoreResult.Builder builder = new ScoreResult.Builder();
        double multiplier = input.archetype().getScoreMultiplier();
        double sum = 0.0;

        for (Evaluatable c : components) {
            double pts = c.evaluate(input);
            if (!(c instanceof LikesScore)) pts *= multiplier;
            builder.addEntry(c.label(), pts);
            sum += pts;
        }
        for (Evaluatable p : penalties) {
            double pts = p.evaluate(input);
            builder.addEntry(p.label(), pts);
            sum += pts;
        }

        boolean lechonOnly =
                !input.plan().getTrays().isEmpty()
                        && input.plan().getTrays().stream()
                                .allMatch(t -> t.getDish().isCrowdFavorite());

        // Contacting the church or inviting guests is free but earns points, so it counts as doing
        // something.
        boolean didNothing =
                !input.plan().isChurchContacted() && input.plan().getInvitedGuests().isEmpty();

        return builder.totalScore(Math.round(Math.max(0.0, Math.min(100.0, sum))))
                .allergicGuestsAffected((int) input.allergicGuests())
                .totalApSpent(input.totalApSpent())
                .lechonOnly(lechonOnly)
                .didNothingThatScores(didNothing)
                .build();
    }
}
