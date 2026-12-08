package com.handana.actions;

import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.engine.time.Phase;
import com.handana.exceptions.GameException;
import com.handana.exceptions.NpcUnavailableException;
import com.handana.model.npcs.NPC;

import java.util.List;

/**
 * Talking is free. GREET gives the NPC's greeting; ASK_PREFERENCES uses the ask-around templates
 * (IDGAF cannot see preferences or allergies and only gets the useless line). TODO(npc-placement):
 * NPCs are not tied to a place yet, so any available NPC can be talked to anywhere.
 */
@Author(name = "TBD", date = "2026-12-01")
public class TalkAction extends CommandAction {
    public enum Topic {
        GREET,
        ASK_PREFERENCES
    }

    private final NPC npc;
    private final Topic topic;

    public TalkAction(NPC npc, Topic topic) {
        this.npc = npc;
        this.topic = topic;
    }

    @Override
    public boolean canDo(GameContext context) {
        return npc != null && npc.isFoundAt(context.getCurrentPlace());
    }

    @Override
    public int apCost(GameContext context) {
        return 0;
    }

    /** Refuses if the NPC is away right now. */
    @Override
    protected void validate(GameContext context) throws GameException {
        Phase phase = context.getScheduler().getCurrentPhase(context.getPlayer());
        if (!npc.isAvailable(phase))
            throw new NpcUnavailableException(npc.getName(), npc.getNextAvailablePhase());
    }

    /** Returns the greeting, or what the NPC likes and is allergic to. */
    @Override
    public String execute(GameContext context) {
        if (topic == Topic.GREET) return npc.getGreeting();
        List<String> lines =
                context.getData()
                        .getDialogue()
                        .askAround(
                                npc,
                                context.getPlayer().getArchetype().isBlindToPreferences(),
                                context.getRoller());
        return String.join(" ", lines);
    }
}
