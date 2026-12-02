package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.exceptions.GameException;

/**
 * Anything the player does (Command pattern). {@link #perform} is the template method: canDo ->
 * validate -> pay AP -> execute -> tell observers. Subclasses fill in the steps.
 */
@Author(name = "TBD", date = "2026-12-01")
public abstract class CommandAction {

    /** Runs the whole action in order: check, validate, pay AP, do it, tell observers. */
    public final String perform(GameContext context) throws GameException {
        if (!canDo(context)) {
            // The UI should call canDo() first and grey the option out; reaching here is a bug.
            throw new IllegalStateException(
                    getClass().getSimpleName() + " cannot be performed right now");
        }
        validate(context);
        int cost = apCost(context);
        if (cost > 0) {
            context.getPlayer().spendAp(cost);
            context.recordApSpent(cost);
        }
        String result = execute(context);
        context.notifyObservers(result);
        return result;
    }

    /** Cheap yes/no check the UI can use to enable or disable a button. */
    public abstract boolean canDo(GameContext context);

    /** How much AP this action costs right now. */
    public abstract int apCost(GameContext context);

    /**
     * Checks that can fail with a message for the player (closed shop, NPC away). Runs BEFORE AP is
     * spent, so a refused action never costs anything.
     */
    protected void validate(GameContext context) throws GameException {}

    /** Does the actual work and returns a message to show. */
    public abstract String execute(GameContext context) throws GameException;
}
