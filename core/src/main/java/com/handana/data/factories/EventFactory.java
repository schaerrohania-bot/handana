package com.handana.data.factories;

import static com.handana.data.Records.dbl;
import static com.handana.data.Records.num;
import static com.handana.data.Records.requireStr;

import com.handana.annotations.Author;
import com.handana.data.source.DataSource;
import com.handana.events.base.DailyEvent;
import com.handana.events.base.GuaranteedEvent;
import com.handana.events.daily.DecorationBreaks;
import com.handana.events.daily.PowerOutage;
import com.handana.events.daily.PriceHike;
import com.handana.events.daily.RandomDonation;
import com.handana.events.daily.RelativeFavor;
import com.handana.events.daily.ShopOutOfStock;
import com.handana.events.daily.SurpriseDiscount;
import com.handana.events.daily.TalentCancels;
import com.handana.events.guaranteed.Bagyo;
import com.handana.events.guaranteed.ElectionTakeover;
import com.handana.events.guaranteed.ViralPost;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Builds the event pools from events.json. Unknown ids fail loudly so a typo cannot silently drop
 * an event.
 */
@Author(name = "TBD", date = "2026-12-01")
public class EventFactory {
    private final DataSource source;

    public EventFactory(DataSource source) {
        this.source = source;
    }

    /** The chance (percent) of a daily event. */
    public int dailyChancePercent() {
        return (int) source.getNumber("dailyChancePercent", 30);
    }

    /** Builds the big mid-week events from events.json. */
    public List<GuaranteedEvent> createGuaranteed() {
        List<GuaranteedEvent> out = new ArrayList<>();
        for (Map<String, Object> row : source.getRecords("guaranteed")) {
            String id = requireStr(row, "id");
            out.add(
                    switch (id) {
                        case "Bagyo" -> new Bagyo();
                        case "ViralPost" ->
                                new ViralPost(
                                        num(row, "extraVisitors", 15),
                                        dbl(row, "shopCostMultiplier", 1.3));
                        case "ElectionTakeover" ->
                                new ElectionTakeover(
                                        num(row, "candidatePenalty", -6),
                                        num(row, "neutralBonus", 5));
                        default ->
                                throw new IllegalArgumentException(
                                        "Unknown guaranteed event: " + id);
                    });
        }
        return out;
    }

    /** Builds the small random events from events.json. */
    public List<DailyEvent> createDaily() {
        List<DailyEvent> out = new ArrayList<>();
        for (Map<String, Object> row : source.getRecords("daily")) {
            String id = requireStr(row, "id");
            out.add(
                    switch (id) {
                        case "ShopOutOfStock" -> new ShopOutOfStock();
                        case "PriceHike" -> new PriceHike(dbl(row, "multiplier", 1.2));
                        case "SurpriseDiscount" ->
                                new SurpriseDiscount(dbl(row, "multiplier", 0.8));
                        case "DecorationBreaks" -> new DecorationBreaks();
                        case "TalentCancels" -> new TalentCancels();
                        case "RelativeFavor" -> new RelativeFavor();
                        case "PowerOutage" -> new PowerOutage();
                        case "RandomDonation" ->
                                new RandomDonation(
                                        num(row, "diceSides", 20), num(row, "apMultiplier", 3));
                        default -> throw new IllegalArgumentException("Unknown daily event: " + id);
                    });
        }
        return out;
    }
}
