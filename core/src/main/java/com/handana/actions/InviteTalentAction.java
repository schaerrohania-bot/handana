package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.model.items.Talent;

/** Books a local artist (10 AP) or a celebrity (25 AP) by phone. One booking per kind. */
@Author(name = "TBD", date = "2026-12-01")
public class InviteTalentAction extends CommandAction {
    private final Talent talent;

    public InviteTalentAction(Talent talent) {
        this.talent = talent;
    }

    @Override
    public boolean canDo(GameContext context) {
        return talent != null && !context.getPlan().hasTalent(talent);
    }

    @Override
    public int apCost(GameContext context) {
        return context.getPriceCalculator().calculate(talent.getBaseCost());
    }

    /** Books the act for the fiesta. */
    @Override
    public String execute(GameContext context) {
        context.getPlan().addTalent(talent);
        return "Booked " + talent.getName();
    }
}
