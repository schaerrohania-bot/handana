package com.handana.ui.scene;

import com.handana.actions.CommandAction;
import com.handana.actions.ContactChurchAction;
import com.handana.actions.TalkAction;
import com.handana.annotations.Author;
import com.handana.engine.core.GameContext;
import com.handana.exceptions.GameException;
import com.handana.model.npcs.NPC;
import com.handana.model.npcs.PreferenceProfile;
import com.handana.model.npcs.Priest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One conversation in the message window. It starts with the NPC's greeting. "Ask" shows what they
 * like and dislike (as sprites) and any allergy. Padre Theo can also arrange the procession. IDGAF
 * cannot understand people, so for him Ask shows no preferences or allergies.
 */
@Author(name = "TBD", date = "2026-12-05")
public final class DialogueSession {

    public enum Option {
        ASK("Ask"),
        ARRANGE_PROCESSION("Arrange procession"),
        CLOSE("Close");

        private final String label;

        Option(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final NPC npc;
    private final GameContext ctx;
    private String text;
    private boolean asked;
    private boolean closed;

    public DialogueSession(NPC npc, GameContext ctx) {
        this.npc = npc;
        this.ctx = ctx;
        this.text = speak(new TalkAction(npc, TalkAction.Topic.GREET));
    }

    public NPC getNpc() {
        return npc;
    }

    /** What the NPC (or the game) is saying right now. */
    public String getText() {
        return text;
    }

    public boolean isClosed() {
        return closed;
    }

    /** The buttons to show: Ask (if they have preferences), Arrange procession (priest), Close. */
    public List<Option> getOptions() {
        List<Option> options = new ArrayList<>();
        if (!asked && hasPreferences()) {
            options.add(Option.ASK);
        }
        if (npc instanceof Priest && !ctx.getPlan().isChurchContacted()) {
            options.add(Option.ARRANGE_PROCESSION);
        }
        options.add(Option.CLOSE);
        return options;
    }

    /** Names of foods and decorations they like (empty until asked, and always empty for IDGAF). */
    public List<String> getLikes() {
        return canSeePreferences() ? npc.getPreferences().getFavorites() : Collections.emptyList();
    }

    public List<String> getDislikes() {
        return canSeePreferences() ? npc.getPreferences().getDislikes() : Collections.emptyList();
    }

    /** "Allergic to: Shellfish", or an empty string. */
    public String getAllergyNote() {
        if (!canSeePreferences() || npc.getPreferences().getAllergies().isEmpty()) {
            return "";
        }
        return "Allergic to: " + String.join(", ", npc.getPreferences().getAllergies());
    }

    /** Runs the chosen button. */
    public void choose(Option option) {
        switch (option) {
            case ASK -> {
                text = speak(new TalkAction(npc, TalkAction.Topic.ASK_PREFERENCES));
                asked = true;
            }
            case ARRANGE_PROCESSION -> text = speak(new ContactChurchAction());
            case CLOSE -> closed = true;
        }
    }

    private boolean hasPreferences() {
        PreferenceProfile p = npc.getPreferences();
        return !p.getFavorites().isEmpty()
                || !p.getDislikes().isEmpty()
                || !p.getAllergies().isEmpty();
    }

    private boolean canSeePreferences() {
        return asked && !ctx.getPlayer().getArchetype().isBlindToPreferences();
    }

    /** Runs an action and returns its message, or the reason it was refused. */
    private String speak(CommandAction action) {
        if (!action.canDo(ctx)) {
            return "...";
        }
        try {
            return action.perform(ctx);
        } catch (GameException e) {
            return GameMessages.of(e);
        }
    }
}
