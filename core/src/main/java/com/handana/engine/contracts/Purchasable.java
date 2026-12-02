package com.handana.engine.contracts;

import com.handana.annotations.Author;

/** Anything the player can buy: it has a base cost and a source (which shop). */
@Author(name = "TBD", date = "2026-12-01")
public interface Purchasable {
    int getBaseCost();

    String getSource();
}
