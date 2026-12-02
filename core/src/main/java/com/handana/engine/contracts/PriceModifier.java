package com.handana.engine.contracts;

import com.handana.annotations.Author;

/** One step in the price chain: takes a cost and returns a changed cost. */
@Author(name = "TBD", date = "2026-12-01")
@FunctionalInterface
public interface PriceModifier {
    double modify(double cost);
}
