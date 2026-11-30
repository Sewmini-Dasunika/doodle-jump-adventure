package com.adventureplatformer.model;

/** A designated trigger; only the ghost can activate it in the prototype. */
public record CloneSwitch(double x, double y, int width, int height) {
    public boolean overlaps(PlayerSnapshot ghost) {
        return ghost != null && ghost.x() < x + width && ghost.x() + GameConfig.PLAYER_WIDTH > x
                && ghost.y() < y + height && ghost.y() + GameConfig.PLAYER_HEIGHT > y;
    }
}
