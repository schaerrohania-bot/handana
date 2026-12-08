package com.handana.data;

import static com.handana.data.Records.num;
import static com.handana.data.Records.requireStr;
import static com.handana.data.Records.str;

import com.handana.annotations.Author;
import com.handana.archetypes.Archetype;
import com.handana.data.content.DialogueBank;
import com.handana.data.content.EndingInfo;
import com.handana.data.content.EndingTexts;
import com.handana.data.factories.ArchetypeFactory;
import com.handana.data.factories.EventFactory;
import com.handana.data.factories.ItemFactory;
import com.handana.data.factories.NPCFactory;
import com.handana.data.source.GsonDataSourceAdapter;
import com.handana.data.source.ResourceOpener;
import com.handana.endings.EndingId;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reads the five data files and builds {@link GameData}. */
@Author(name = "TBD", date = "2026-12-01")
public final class GameDataLoader {
    public static final String ITEMS = "data/items.json";
    public static final String NPCS = "data/npcs.json";
    public static final String EVENTS = "data/events.json";
    public static final String DIALOGUE = "data/dialogue.json";
    public static final String ENDINGS = "data/endings.json";

    private GameDataLoader() {}

    /** Reads all five data files and builds the game content. */
    public static GameData load(ResourceOpener opener) {
        GsonDataSourceAdapter source = new GsonDataSourceAdapter();
        read(source, "items", ITEMS, opener);
        read(source, "npcs", NPCS, opener);
        read(source, "events", EVENTS, opener);
        read(source, "dialogue", DIALOGUE, opener);
        read(source, "endings", ENDINGS, opener);

        ItemFactory items = new ItemFactory(source);
        NPCFactory npcs = new NPCFactory(source);
        EventFactory events = new EventFactory(source);

        List<EndingInfo> endings = new ArrayList<>();
        for (Map<String, Object> r : source.getRecords("normalRanges")) {
            endings.add(
                    new EndingInfo(
                            str(r, "id", ""),
                            num(r, "min", 0),
                            num(r, "max", 100),
                            str(r, "title", ""),
                            str(r, "summary", "")));
        }

        return new GameData(
                items.createDishes(),
                items.createDecorations(),
                items.createTalents(),
                npcs.createLocals(),
                npcs.createNonLocals(),
                npcs.createVendors(),
                npcs.createPriest(),
                npcs.createCelebrities(),
                npcs.createLocalArtists(),
                events.createGuaranteed(),
                events.createDaily(),
                events.dailyChancePercent(),
                dialogue(source),
                endings,
                endingTexts(source));
    }

    /**
     * Reads the ending text from endings.json: "sharedTexts" (one paragraph per normal ending), the
     * "text" of each secret ending, and one list of {id, title, dialogue} per archetype (named like
     * "BaseGuy" or "People Pleaser").
     */
    private static EndingTexts endingTexts(GsonDataSourceAdapter source) {
        Map<String, String> shared = new HashMap<>();
        for (Map.Entry<String, Object> e : source.getObject("sharedTexts").entrySet()) {
            shared.put(EndingId.fromLooseName(e.getKey()).name(), String.valueOf(e.getValue()));
        }
        Map<String, String> secret = new HashMap<>();
        for (Map<String, Object> row : source.getRecords("secretEndings")) {
            if (row.get("text") != null) {
                secret.put(
                        EndingId.fromLooseName(requireStr(row, "id")).name(),
                        String.valueOf(row.get("text")));
            }
        }
        Map<String, Map<String, String>> archetype = new HashMap<>();
        for (Archetype a : new ArchetypeFactory().createAll()) {
            Map<String, String> lines = new HashMap<>();
            for (Map<String, Object> row : archetypeEndings(source, a)) {
                lines.put(
                        EndingId.fromLooseName(requireStr(row, "id")).name(),
                        requireStr(row, "dialogue"));
            }
            archetype.put(a.getKey(), lines);
        }
        return new EndingTexts(shared, secret, archetype);
    }

    /** Finds an archetype's ending list under its name: "People Pleaser", "BaseGuy", ... */
    private static List<Map<String, Object>> archetypeEndings(
            GsonDataSourceAdapter source, Archetype archetype) {
        for (String name :
                List.of(
                        archetype.getName(),
                        archetype.getName().replace(" ", ""),
                        archetype.getKey())) {
            List<Map<String, Object>> rows = source.getRecords(name);
            if (!rows.isEmpty()) {
                return rows;
            }
        }
        return List.of();
    }

    @SuppressWarnings("unchecked")
    private static DialogueBank dialogue(GsonDataSourceAdapter source) {
        Map<String, Object> d = source.getObject("dialogue");
        return new DialogueBank(
                (List<String>) d.getOrDefault("openingShared", List.of()),
                (Map<String, String>) d.getOrDefault("archetypeOpening", Map.of()),
                (List<String>) d.getOrDefault("arrival", List.of()),
                (List<String>) d.getOrDefault("arrivalIdgaf", List.of()),
                (Map<String, List<String>>) d.getOrDefault("askTemplates", Map.of()),
                (Map<String, Map<String, Object>>) d.getOrDefault("archetypeInfo", Map.of()),
                String.valueOf(d.getOrDefault("phoneInvite", "")));
    }

    private static void read(
            GsonDataSourceAdapter source, String name, String path, ResourceOpener opener) {
        try (Reader reader = opener.open(path)) {
            source.load(name, reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read data file " + path, e);
        }
    }
}
