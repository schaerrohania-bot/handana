package com.handana.model.items;

import com.handana.annotations.Author;

/** A bookable act type: "Local Artist" or "Celebrity". Fee and backup fee come from items.json. */
@Author(name = "TBD", date = "2026-12-01")
public class Talent extends Item {
    private final boolean celebrity;
    private final int backupCost;

    public Talent(String name, int baseCost, int backupCost, boolean celebrity) {
        super(name, baseCost, "PHONE");
        this.celebrity = celebrity;
        this.backupCost = backupCost;
    }

    public boolean isCelebrity() {
        return celebrity;
    }

    public int getBackupCost() {
        return backupCost;
    }
}
