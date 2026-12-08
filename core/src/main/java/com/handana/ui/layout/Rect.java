package com.handana.ui.layout;

/** A rectangle on the virtual screen. Origin is the bottom-left corner, y goes up. */
public record Rect(float x, float y, float w, float h) {

    public float right() {
        return x + w;
    }

    public float top() {
        return y + h;
    }

    /** True if the point is inside (used for mouse clicks). */
    public boolean contains(float px, float py) {
        return px >= x && px <= right() && py >= y && py <= top();
    }

    public boolean overlaps(Rect o) {
        return x < o.right() && right() > o.x && y < o.top() && top() > o.y;
    }

    /** True if this rectangle lies completely inside the other one. */
    public boolean isInside(Rect o) {
        return x >= o.x && right() <= o.right() && y >= o.y && top() <= o.top();
    }
}
