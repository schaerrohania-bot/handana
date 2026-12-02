package com.handana.engine.time;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.handana.annotations.Author;
import com.handana.engine.contracts.Savable;
import com.handana.model.plan.FiestaPlan;
import com.handana.model.plan.QualityStar;
import com.handana.model.plan.Tray;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Holds outsourced orders until they arrive (2 days after ordering). */
@Author(name = "TBD", date = "2026-12-01")
public class DeliveryQueue implements Savable {
    private static final Gson GSON = new Gson();

    private final FiestaPlan.Catalog catalog;
    private final List<Tray> pending = new ArrayList<>();

    public DeliveryQueue() {
        this(null);
    }

    public DeliveryQueue(FiestaPlan.Catalog catalog) {
        this.catalog = catalog;
    }

    /** Adds an outsourced order that has not arrived yet. */
    public void enqueue(Tray tray) {
        pending.add(tray);
    }

    /** How many orders are still on the way. */
    public int pendingCount() {
        return pending.size();
    }

    /**
     * Moves every order that is due on {@code currentDay} into the plan and returns what arrived.
     */
    public List<Tray> collectDue(int currentDay, FiestaPlan plan) {
        // Local class (design doc 5.8): only needed inside this one method.
        class Arrival {
            final Tray tray;

            Arrival(Tray tray) {
                this.tray = tray;
            }
        }
        List<Arrival> arrivals = new ArrayList<>();
        Iterator<Tray> it = pending.iterator();
        while (it.hasNext()) {
            Tray t = it.next();
            if (t.getDeliveryDay() <= currentDay) {
                arrivals.add(new Arrival(t));
                it.remove();
            }
        }
        List<Tray> delivered = new ArrayList<>();
        for (Arrival a : arrivals) {
            plan.addTray(a.tray);
            delivered.add(a.tray);
        }
        return delivered;
    }

    @Override
    public String toJson() {
        JsonArray arr = new JsonArray();
        for (Tray tray : pending) {
            JsonObject j = new JsonObject();
            j.addProperty("dish", tray.getDish().getName());
            j.addProperty("star", tray.getStar().name());
            j.addProperty("day", tray.getDeliveryDay());
            arr.add(j);
        }
        JsonObject o = new JsonObject();
        o.add("pending", arr);
        return GSON.toJson(o);
    }

    @Override
    public void fromJson(String json) {
        JsonObject o = GSON.fromJson(json, JsonObject.class);
        pending.clear();
        for (JsonElement e : o.getAsJsonArray("pending")) {
            if (catalog == null)
                throw new IllegalStateException("A catalog is needed to restore orders");
            JsonObject j = e.getAsJsonObject();
            var dish = catalog.dish(j.get("dish").getAsString());
            if (dish == null) throw new IllegalArgumentException("Unknown dish in save: " + j);
            pending.add(
                    new Tray(
                            dish,
                            QualityStar.valueOf(j.get("star").getAsString()),
                            j.get("day").getAsInt()));
        }
    }
}
