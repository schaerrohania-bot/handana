package com.handana.data.content;

import com.handana.annotations.Author;
import com.handana.endings.EndingId;

import java.util.List;
import java.util.Map;

/**
 * Ending text from endings.json. A normal ending shows the shared text, then the archetype's own
 * line. A secret ending shows only its own text. Missing text becomes an empty list, never a crash.
 */
@Author(name = "TBD", date = "2026-12-02")
public final class EndingTexts {
    private final Map<String, String> shared;
    private final Map<String, String> secret;
    private final Map<String, Map<String, String>> archetype;

    public EndingTexts(
            Map<String, String> shared,
            Map<String, String> secret,
            Map<String, Map<String, String>> archetype) {
        this.shared = Map.copyOf(shared);
        this.secret = Map.copyOf(secret);
        this.archetype = Map.copyOf(archetype);
    }

    public static EndingTexts empty() {
        return new EndingTexts(Map.of(), Map.of(), Map.of());
    }

    /** The lines to show for this ending and archetype, in order. */
    public List<String> textFor(EndingId id, String archetypeKey) {
        if (id.isSecret()) {
            String line = secret.get(id.name());
            return line == null ? List.of() : List.of(line);
        }
        String shared = this.shared.get(id.name());
        String personal = archetype.getOrDefault(archetypeKey, Map.of()).get(id.name());
        if (shared == null && personal == null) return List.of();
        if (personal == null) return List.of(shared);
        if (shared == null) return List.of(personal);
        return List.of(shared, personal);
    }
}
