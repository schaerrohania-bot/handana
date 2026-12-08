package com.handana.ui.scene;

import com.handana.ui.layout.Rect;

/**
 * Something on the place screen the player can click: a person, a shop item, a buy button or the
 * sleep button. {@code target} is the NPC or Item it stands for (null for sleep).
 */
public record Hotspot(
        Kind kind,
        Rect rect,
        String label,
        String artPath,
        Object target,
        boolean enabled,
        int apCost) {

    public enum Kind {
        NPC,
        ITEM,
        BUY,
        SLEEP
    }
}
