package com.handana.model.plan;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.handana.annotations.Author;
import com.handana.engine.contracts.Savable;
import com.handana.model.items.Decoration;
import com.handana.model.items.Dish;
import com.handana.model.items.Talent;
import com.handana.model.npcs.NonLocal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Everything the player has prepared. The lists are hidden behind methods so rules stay in one
 * place.
 */
@Author(name = "TBD", date = "2026-12-01")
public class FiestaPlan implements Savable {

    /** Looks content up by name when a save is loaded. Implemented by GameData. */
    public interface Catalog {
        Dish dish(String name);

        Decoration decoration(String name, String source);

        Talent talent(String name);

        NonLocal nonLocal(String name);
    }

    private static final Gson GSON = new Gson();

    private final Catalog catalog;
    private final List<Tray> trays = new ArrayList<>();
    private final List<Decoration> decorations = new ArrayList<>();
    private final List<Talent> talents = new ArrayList<>();
    private final List<NonLocal> invitedGuests = new ArrayList<>();
    private boolean churchContacted;
    private int extraCrowd;

    /** For tests and code that never loads a save. */
    public FiestaPlan() {
        this(null);
    }

    public FiestaPlan(Catalog catalog) {
        this.catalog = catalog;
    }

    /** Adds a delivered tray of food. */
    public void addTray(Tray tray) {
        trays.add(tray);
    }

    /** Adds a decoration lot or chair set. */
    public void addDecoration(Decoration deco) {
        decorations.add(deco);
    }

    /** Removes a decoration (it broke). */
    public boolean removeDecoration(Decoration deco) {
        return decorations.remove(deco);
    }

    /** Books a performer. */
    public void addTalent(Talent talent) {
        talents.add(talent);
    }

    /** Removes a performer (cancelled). */
    public boolean removeTalent(Talent talent) {
        return talents.remove(talent);
    }

    /** Invites a non-local guest (no duplicates). */
    public void inviteGuest(NonLocal guest) {
        if (!invitedGuests.contains(guest)) invitedGuests.add(guest);
    }

    public void setChurchContacted(boolean contacted) {
        this.churchContacted = contacted;
    }

    /** Adds unnamed visitors (Viral Post). */
    public void addExtraCrowd(int count) {
        this.extraCrowd += count;
    }

    /** True if a decoration, entertainment lot or talent with this name is part of the plan. */
    public boolean hasKind(String name) {
        return decorations.stream().anyMatch(d -> d.getName().equalsIgnoreCase(name))
                || talents.stream().anyMatch(t -> t.getName().equalsIgnoreCase(name));
    }

    public boolean hasTalent(Talent talent) {
        return talents.contains(talent);
    }

    /** Total seats from all chair sets. */
    public int totalSeats() {
        return decorations.stream().mapToInt(Decoration::getSeatCapacity).sum();
    }

    /** Total guests the food can feed. */
    public int totalPortions() {
        return trays.stream().mapToInt(Tray::getCoverage).sum();
    }

    public List<Tray> getTrays() {
        return Collections.unmodifiableList(trays);
    }

    public List<Decoration> getDecorations() {
        return Collections.unmodifiableList(decorations);
    }

    public List<Talent> getTalents() {
        return Collections.unmodifiableList(talents);
    }

    public List<NonLocal> getInvitedGuests() {
        return Collections.unmodifiableList(invitedGuests);
    }

    public boolean isChurchContacted() {
        return churchContacted;
    }

    public int getExtraCrowd() {
        return extraCrowd;
    }

    @Override
    public String toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("churchContacted", churchContacted);
        o.addProperty("extraCrowd", extraCrowd);
        JsonArray t = new JsonArray();
        for (Tray tray : trays) {
            JsonObject j = new JsonObject();
            j.addProperty("dish", tray.getDish().getName());
            j.addProperty("star", tray.getStar().name());
            j.addProperty("day", tray.getDeliveryDay());
            t.add(j);
        }
        o.add("trays", t);
        JsonArray d = new JsonArray();
        for (Decoration deco : decorations) {
            JsonObject j = new JsonObject();
            j.addProperty("name", deco.getName());
            j.addProperty("source", deco.getSource());
            d.add(j);
        }
        o.add("decorations", d);
        JsonArray tal = new JsonArray();
        talents.forEach(x -> tal.add(x.getName()));
        o.add("talents", tal);
        JsonArray g = new JsonArray();
        invitedGuests.forEach(x -> g.add(x.getName()));
        o.add("guests", g);
        return GSON.toJson(o);
    }

    @Override
    public void fromJson(String json) {
        JsonObject o = GSON.fromJson(json, JsonObject.class);
        boolean hasContent =
                o.getAsJsonArray("trays").size()
                                + o.getAsJsonArray("decorations").size()
                                + o.getAsJsonArray("talents").size()
                                + o.getAsJsonArray("guests").size()
                        > 0;
        if (hasContent && catalog == null) {
            throw new IllegalStateException(
                    "A catalog is needed to restore a plan that has content");
        }
        churchContacted = o.get("churchContacted").getAsBoolean();
        extraCrowd = o.get("extraCrowd").getAsInt();
        trays.clear();
        decorations.clear();
        talents.clear();
        invitedGuests.clear();
        for (JsonElement e : o.getAsJsonArray("trays")) {
            JsonObject j = e.getAsJsonObject();
            trays.add(
                    new Tray(
                            require(catalog.dish(j.get("dish").getAsString()), j, "dish"),
                            QualityStar.valueOf(j.get("star").getAsString()),
                            j.get("day").getAsInt()));
        }
        for (JsonElement e : o.getAsJsonArray("decorations")) {
            JsonObject j = e.getAsJsonObject();
            decorations.add(
                    require(
                            catalog.decoration(
                                    j.get("name").getAsString(), j.get("source").getAsString()),
                            j,
                            "decoration"));
        }
        for (JsonElement e : o.getAsJsonArray("talents")) {
            talents.add(require(catalog.talent(e.getAsString()), e, "talent"));
        }
        for (JsonElement e : o.getAsJsonArray("guests")) {
            invitedGuests.add(require(catalog.nonLocal(e.getAsString()), e, "guest"));
        }
    }

    private static <T> T require(T found, JsonElement source, String what) {
        if (found == null)
            throw new IllegalArgumentException("Unknown " + what + " in save: " + source);
        return found;
    }
}
