package com.handana.model.places;

import com.handana.annotations.Author;
import com.handana.engine.time.Phase;
import com.handana.model.npcs.Vendor;

import java.util.Set;

/** A place that sells items and has a vendor. */
@Author(name = "TBD", date = "2026-12-01")
public abstract class Shop extends Place {
    private final Vendor vendor;
    private final String sourceCode;

    protected Shop(String name, Set<Phase> openPhases, Vendor vendor, String sourceCode) {
        super(name, openPhases);
        this.vendor = vendor;
        this.sourceCode = sourceCode;
    }

    public Vendor getVendor() {
        return vendor;
    }

    /** Matches {@code Item.getSource()}: GS, PB, D1 or D2. */
    public String getSourceCode() {
        return sourceCode;
    }
}
