package com.handana.events.guaranteed;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.events.base.GuaranteedEvent;

/**
 * Two candidates fight over the fiesta. The player picks a sponsor or stays neutral.
 * TODO(election): the sponsors' perks (free food / free decorations / paid talent) are not
 * implemented yet.
 */
@Author(name = "TBD", date = "2026-12-01")
public class ElectionTakeover extends GuaranteedEvent {
    public enum Choice {
        CANDIDATE_A,
        CANDIDATE_B,
        NEUTRAL
    }

    private final int candidatePenalty;
    private final int neutralBonus;
    private Choice choice = Choice.NEUTRAL;

    public ElectionTakeover(int candidatePenalty, int neutralBonus) {
        super("ElectionTakeover", "Election Takeover");
        this.candidatePenalty = candidatePenalty;
        this.neutralBonus = neutralBonus;
    }

    public void setChoice(Choice choice) {
        this.choice = choice;
    }

    public Choice getChoice() {
        return choice;
    }

    @Override
    public void apply(GameContext context) {
        // Everyone dislikes the candidate's banner: it is a penalty, so StoryScore lets it go below
        // zero.
        context.addStoryPoints(choice == Choice.NEUTRAL ? neutralBonus : candidatePenalty);
    }

    @Override
    public boolean requiresChoice() {
        return true;
    }

    @Override
    public boolean isGood() {
        return choice == Choice.NEUTRAL;
    }
}
