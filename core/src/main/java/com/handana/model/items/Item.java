package com.handana.model.items;

import com.handana.annotations.Author;
import com.handana.engine.contracts.Purchasable;
import com.handana.util.Slug;

/** Something the player can buy. Has a name and a base AP cost. */
@Author(name = "TBD", date = "2026-12-01")
public abstract class Item implements Purchasable {
    private final String name;
    private final int baseCost;
    private final String source;

    protected Item(String name, int baseCost, String source) {
        if (baseCost < 0)
            throw new IllegalArgumentException("Base cost cannot be negative: " + baseCost);
        this.name = name;
        this.baseCost = baseCost;
        this.source = source;
    }

    public String getName() {
        return name;
    }

    /** Stable id, also the icon file name: assets/art/items/{id}.png */
    public String getId() {
        return Slug.of(name);
    }

    @Override
    public int getBaseCost() {
        return baseCost;
    }

    @Override
    public String getSource() {
        return source;
    }
}
