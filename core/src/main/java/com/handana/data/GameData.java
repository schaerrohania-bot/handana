package com.handana.data;

import com.handana.annotations.Author;
import com.handana.data.content.DialogueBank;
import com.handana.data.content.EndingInfo;
import com.handana.data.content.EndingTexts;
import com.handana.events.base.DailyEvent;
import com.handana.events.base.GuaranteedEvent;
import com.handana.model.items.Decoration;
import com.handana.model.items.Dish;
import com.handana.model.items.Item;
import com.handana.model.items.Talent;
import com.handana.model.npcs.Celebrity;
import com.handana.model.npcs.Local;
import com.handana.model.npcs.LocalArtist;
import com.handana.model.npcs.NonLocal;
import com.handana.model.npcs.Priest;
import com.handana.model.npcs.Vendor;
import com.handana.model.plan.FiestaPlan;

import java.util.ArrayList;
import java.util.List;

/**
 * All content loaded from the data files, immutable once built. Pass it in where it is needed
 * rather than reaching for a global (design doc 5.3, Singleton note). Also the lookup used when
 * loading saves.
 */
@Author(name = "TBD", date = "2026-12-01")
public class GameData implements FiestaPlan.Catalog {
    private final List<Dish> dishes;
    private final List<Decoration> decorations;
    private final List<Talent> talents;
    private final List<Local> locals;
    private final List<NonLocal> nonLocals;
    private final List<Vendor> vendors;
    private final Priest priest;
    private final List<Celebrity> celebrities;
    private final List<LocalArtist> localArtists;
    private final List<GuaranteedEvent> guaranteedEvents;
    private final List<DailyEvent> dailyEvents;
    private final int dailyEventChancePercent;
    private final DialogueBank dialogue;
    private final List<EndingInfo> endingRanges;
    private final EndingTexts endingTexts;

    public GameData(
            List<Dish> dishes,
            List<Decoration> decorations,
            List<Talent> talents,
            List<Local> locals,
            List<NonLocal> nonLocals,
            List<Vendor> vendors,
            Priest priest,
            List<Celebrity> celebrities,
            List<LocalArtist> localArtists,
            List<GuaranteedEvent> guaranteedEvents,
            List<DailyEvent> dailyEvents,
            int dailyEventChancePercent,
            DialogueBank dialogue,
            List<EndingInfo> endingRanges,
            EndingTexts endingTexts) {
        this.dishes = List.copyOf(dishes);
        this.decorations = List.copyOf(decorations);
        this.talents = List.copyOf(talents);
        this.locals = List.copyOf(locals);
        this.nonLocals = List.copyOf(nonLocals);
        this.vendors = List.copyOf(vendors);
        this.priest = priest;
        this.celebrities = List.copyOf(celebrities);
        this.localArtists = List.copyOf(localArtists);
        this.guaranteedEvents = List.copyOf(guaranteedEvents);
        this.dailyEvents = List.copyOf(dailyEvents);
        this.dailyEventChancePercent = dailyEventChancePercent;
        this.dialogue = dialogue;
        this.endingRanges = List.copyOf(endingRanges);
        this.endingTexts = endingTexts;
    }

    public List<Dish> getDishes() {
        return dishes;
    }

    public List<Decoration> getDecorations() {
        return decorations;
    }

    public List<Talent> getTalents() {
        return talents;
    }

    public List<Local> getLocals() {
        return locals;
    }

    public List<NonLocal> getNonLocals() {
        return nonLocals;
    }

    public List<Vendor> getVendors() {
        return vendors;
    }

    public Priest getPriest() {
        return priest;
    }

    public List<Celebrity> getCelebrities() {
        return celebrities;
    }

    public List<LocalArtist> getLocalArtists() {
        return localArtists;
    }

    public List<GuaranteedEvent> getGuaranteedEvents() {
        return guaranteedEvents;
    }

    public List<DailyEvent> getDailyEvents() {
        return dailyEvents;
    }

    public int getDailyEventChancePercent() {
        return dailyEventChancePercent;
    }

    public DialogueBank getDialogue() {
        return dialogue;
    }

    public List<EndingInfo> getEndingRanges() {
        return endingRanges;
    }

    /** Shared and archetype-specific ending text. */
    public EndingTexts getEndingTexts() {
        return endingTexts;
    }

    /** Everything a shop with this source code ("GS", "PB", "D1", "D2") sells. */
    public List<Item> itemsSoldAt(String sourceCode) {
        List<Item> out = new ArrayList<>();
        dishes.stream().filter(d -> d.getSource().equals(sourceCode)).forEach(out::add);
        decorations.stream().filter(d -> d.getSource().equals(sourceCode)).forEach(out::add);
        return out;
    }

    /** Finds a dish by name (used when loading saves). */
    @Override
    public Dish dish(String name) {
        return dishes.stream()
                .filter(d -> d.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    /** Finds a decoration by name and store. */
    @Override
    public Decoration decoration(String name, String source) {
        return decorations.stream()
                .filter(d -> d.getName().equalsIgnoreCase(name) && d.getSource().equals(source))
                .findFirst()
                .orElse(null);
    }

    /** Finds a talent by name. */
    @Override
    public Talent talent(String name) {
        return talents.stream()
                .filter(t -> t.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    /** Finds a non-local guest by name. */
    @Override
    public NonLocal nonLocal(String name) {
        return nonLocals.stream()
                .filter(n -> n.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}
