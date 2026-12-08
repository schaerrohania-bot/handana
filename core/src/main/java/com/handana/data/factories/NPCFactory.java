package com.handana.data.factories;

import static com.handana.data.Records.requireStr;
import static com.handana.data.Records.str;
import static com.handana.data.Records.strings;

import com.handana.annotations.Author;
import com.handana.data.source.DataSource;
import com.handana.engine.time.Phase;
import com.handana.model.npcs.AgeGroup;
import com.handana.model.npcs.Celebrity;
import com.handana.model.npcs.Local;
import com.handana.model.npcs.LocalArtist;
import com.handana.model.npcs.NonLocal;
import com.handana.model.npcs.PreferenceProfile;
import com.handana.model.npcs.Priest;
import com.handana.model.npcs.Vendor;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds every kind of NPC from npcs.json. */
@Author(name = "TBD", date = "2026-12-01")
public class NPCFactory {
    private static final Set<Phase> ALL_DAY = EnumSet.allOf(Phase.class);

    private final DataSource source;

    public NPCFactory(DataSource source) {
        this.source = source;
    }

    /** Builds the 20 townspeople. */
    public List<Local> createLocals() {
        List<Local> out = new ArrayList<>();
        for (Map<String, Object> r : source.getRecords("locals")) {
            out.add(
                    new Local(
                            requireStr(r, "name"),
                            group(r),
                            phases(r),
                            str(r, "greeting", ""),
                            prefs(r),
                            "HOME".equalsIgnoreCase(str(r, "location", ""))));
        }
        return out;
    }

    /** Non-locals are reached by phone, so they are always available. */
    public List<NonLocal> createNonLocals() {
        List<NonLocal> out = new ArrayList<>();
        for (Map<String, Object> r : source.getRecords("nonLocals")) {
            out.add(
                    new NonLocal(
                            requireStr(r, "name"),
                            group(r),
                            ALL_DAY,
                            str(r, "greeting", ""),
                            prefs(r)));
        }
        return out;
    }

    /** Builds the 5 shopkeepers. */
    public List<Vendor> createVendors() {
        List<Vendor> out = new ArrayList<>();
        for (Map<String, Object> r : source.getRecords("vendors")) {
            out.add(
                    new Vendor(
                            requireStr(r, "name"),
                            str(r, "greeting", ""),
                            shop(str(r, "type", ""))));
        }
        return out;
    }

    /** Builds Padre Theo. */
    public Priest createPriest() {
        Map<String, Object> r = source.getObject("priest");
        if (r.isEmpty()) throw new IllegalArgumentException("npcs.json has no 'priest' entry");
        return new Priest(
                requireStr(r, "name"), group(r), phases(r), str(r, "greeting", ""), prefs(r));
    }

    /** Celebrities are booked by phone, so they have no opening hours. */
    public List<Celebrity> createCelebrities() {
        List<Celebrity> out = new ArrayList<>();
        for (Map<String, Object> r : source.getRecords("celebrities")) {
            out.add(
                    new Celebrity(
                            requireStr(r, "name"),
                            AgeGroup.ADULT,
                            ALL_DAY,
                            str(r, "greeting", ""),
                            PreferenceProfile.NONE));
        }
        return out;
    }

    /** Builds the local artists and their available times. */
    public List<LocalArtist> createLocalArtists() {
        List<LocalArtist> out = new ArrayList<>();
        for (Map<String, Object> r : source.getRecords("localArtists")) {
            out.add(
                    new LocalArtist(
                            requireStr(r, "name"),
                            AgeGroup.ADULT,
                            phases(r),
                            str(r, "greeting", ""),
                            PreferenceProfile.NONE));
        }
        return out;
    }

    private static AgeGroup group(Map<String, Object> r) {
        return AgeGroup.parse(requireStr(r, "group"));
    }

    private static Set<Phase> phases(Map<String, Object> r) {
        Set<Phase> out = EnumSet.noneOf(Phase.class);
        for (String p : strings(r, "availability")) out.add(Phase.valueOf(p));
        return out.isEmpty() ? ALL_DAY : out;
    }

    private static PreferenceProfile prefs(Map<String, Object> r) {
        String allergy = r.get("allergy") == null ? null : String.valueOf(r.get("allergy"));
        return new PreferenceProfile(
                strings(r, "likes"),
                strings(r, "dislikes"),
                allergy == null ? List.of() : List.of(allergy));
    }

    private static Vendor.Shop shop(String type) {
        if (type.contains("Public Market")) return Vendor.Shop.PUBLIC_MARKET;
        if (type.contains("Grocery")) return Vendor.Shop.GROCERY;
        if (type.contains("DecoStore1")) return Vendor.Shop.DECO_STORE_1;
        if (type.contains("DecoStore2")) return Vendor.Shop.DECO_STORE_2;
        if (type.contains("Outsourced")) return Vendor.Shop.OUTSOURCED;
        throw new IllegalArgumentException("Unknown vendor type: " + type);
    }
}
