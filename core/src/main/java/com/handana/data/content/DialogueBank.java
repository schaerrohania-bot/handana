package com.handana.data.content;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Roller;
import com.handana.model.npcs.AgeGroup;
import com.handana.model.npcs.NPC;
import com.handana.model.npcs.PreferenceProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Greetings, story panels and the ask-around templates, loaded from dialogue.json. */
@Author(name = "TBD", date = "2026-12-01")
public class DialogueBank {
    private final List<String> openingShared;
    private final Map<String, String> archetypeOpening;
    private final List<String> arrival;
    private final List<String> arrivalIdgaf;
    private final Map<String, List<String>> askTemplates;
    private final Map<String, Map<String, Object>> archetypeInfo;
    private final String phoneInvite;

    public DialogueBank(
            List<String> openingShared,
            Map<String, String> archetypeOpening,
            List<String> arrival,
            List<String> arrivalIdgaf,
            Map<String, List<String>> askTemplates,
            Map<String, Map<String, Object>> archetypeInfo,
            String phoneInvite) {
        this.openingShared = List.copyOf(openingShared);
        this.archetypeOpening = Map.copyOf(archetypeOpening);
        this.arrival = List.copyOf(arrival);
        this.arrivalIdgaf = List.copyOf(arrivalIdgaf);
        this.askTemplates = Map.copyOf(askTemplates);
        this.archetypeInfo = Map.copyOf(archetypeInfo);
        this.phoneInvite = phoneInvite;
    }

    public static DialogueBank empty() {
        return new DialogueBank(List.of(), Map.of(), List.of(), List.of(), Map.of(), Map.of(), "");
    }

    public List<String> getOpeningShared() {
        return openingShared;
    }

    /**
     * The Day 1 arrival panels. IDGAF cannot understand people, so his plaza introduction has a
     * different line (falls back to the normal panels if the data has no IDGAF version).
     */
    public List<String> getArrival(String archetypeKey) {
        if ("IDGAF".equals(archetypeKey) && !arrivalIdgaf.isEmpty()) {
            return arrivalIdgaf;
        }
        return arrival;
    }

    /**
     * Select-screen text for an archetype: keys "character", "startingAp", "days", "pros", "cons".
     */
    public Map<String, Object> getArchetypeInfo(String archetypeName) {
        return archetypeInfo.getOrDefault(archetypeName, Map.of());
    }

    /**
     * Panel 4 of the opening story. Falls back to an empty string if the archetype has no line yet.
     */
    public String getArchetypeOpening(String archetypeName) {
        return archetypeOpening.getOrDefault(archetypeName, "");
    }

    /**
     * What an NPC says when the player asks about their preferences (design doc 3.2). A blind
     * archetype (IDGAF) gets the useless line; otherwise a favorite/dislike line, then an allergy
     * line if needed.
     */
    public List<String> askAround(NPC npc, boolean blind, Roller roller) {
        if (blind) return List.of(pick(templates("IDGAF"), roller, "Ayos lang ako sa kahit ano!"));
        PreferenceProfile prefs = npc.getPreferences();
        List<String> lines = new ArrayList<>();
        if (prefs.getDislikes().isEmpty() && prefs.getFavorites().isEmpty()) {
            lines.add(pick(templates("NoDislikes"), roller, "Wala akong reklamo, kahit ano."));
        } else {
            String template =
                    pick(templates(npc.getAgeGroup().templateKey()), roller, "[FAVORITE]");
            lines.add(fill(template, prefs, roller));
        }
        if (!prefs.getAllergies().isEmpty()) {
            List<String> allergy = templates("Allergy");
            // Template 2 ("sabi ng doktor") is the elders' line, as in the doc.
            String t =
                    npc.getAgeGroup() == AgeGroup.ELDER && allergy.size() > 1
                            ? allergy.get(1)
                            : pick(
                                    allergy.subList(0, Math.min(1, allergy.size())),
                                    roller,
                                    "[ALLERGEN]");
            lines.add(t.replace("[ALLERGEN]", prefs.getAllergies().get(0)));
        }
        return lines;
    }

    private String fill(String template, PreferenceProfile prefs, Roller roller) {
        String out = template;
        if (!prefs.getFavorites().isEmpty())
            out = out.replace("[FAVORITE]", pick(prefs.getFavorites(), roller, ""));
        if (!prefs.getDislikes().isEmpty())
            out = out.replace("[DISLIKE]", pick(prefs.getDislikes(), roller, ""));
        else out = out.replace("[DISLIKE]", "kahit ano");
        return out;
    }

    private List<String> templates(String key) {
        return askTemplates.getOrDefault(key, Collections.emptyList());
    }

    private static String pick(List<String> options, Roller roller, String fallback) {
        if (options.isEmpty()) return fallback;
        return options.get(roller.roll(options.size()) - 1);
    }

    /** The one general message sent when you invite someone by phone. */
    public String getPhoneInvite() {
        return phoneInvite;
    }
}
