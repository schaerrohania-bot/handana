package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.engine.time.Phase;
import com.handana.model.plan.QualityStar;
import com.handana.model.plan.Tray;

/**
 * The Perfectionist rerolls the quality of one tray, once per day. It costs no AP. The new star
 * replaces the old one (even if it is worse), rolled on the same table as buying from that source.
 */
@Author(name = "TBD", date = "2026-12-02")
public class RerollTrayAction extends CommandAction {
    private final Tray tray;

    public RerollTrayAction(Tray tray) {
        this.tray = tray;
    }

    /** Only the Perfectionist, only once a day, and only for a tray that is really in the plan. */
    @Override
    public boolean canDo(GameContext context) {
        return tray != null
                && context.getPlayer().getArchetype().canRerollTrays()
                && !context.isTrayRerollUsed()
                && context.getPlan().getTrays().contains(tray);
    }

    @Override
    public int apCost(GameContext context) {
        return 0;
    }

    /** Rolls a new star for the tray and uses up today's reroll. */
    @Override
    public String execute(GameContext context) {
        boolean morning =
                context.getScheduler().getCurrentPhase(context.getPlayer()) == Phase.MORNING;
        QualityStar before = tray.getStar();
        QualityStar after =
                context.getStarTable()
                        .rollStar(tray.getDish().getSource(), morning, context.getRoller());
        tray.setStar(after);
        context.setTrayRerollUsed(true);
        return "Rerolled " + tray.getDish().getName() + ": " + before + " -> " + after;
    }
}
