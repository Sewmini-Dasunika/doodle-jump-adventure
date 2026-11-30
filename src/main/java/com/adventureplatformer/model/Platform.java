package com.adventureplatformer.model;

/** Immutable world-space platform with configurable solid faces. */
public record Platform(double x, double y, int width, int height, Surface surface) {
    public enum Surface { BOTH, TOP_ONLY, BOTTOM_ONLY }
    public Platform(double x, double y) {
        this(x, y, GameConfig.PLATFORM_WIDTH, GameConfig.PLATFORM_HEIGHT, Surface.BOTH);
    }
    public Platform(double x, double y, int width, int height) {
        this(x, y, width, height, Surface.BOTH);
    }
    public Platform {
        if (!Double.isFinite(x) || !Double.isFinite(y) || width <= 0 || height <= 0 || surface == null)
            throw new IllegalArgumentException("Invalid platform");
    }
    public double bottom() { return y + height; }
    public boolean supports(GravityDirection gravity) {
        return surface == Surface.BOTH || (gravity == GravityDirection.DOWN
                ? surface == Surface.TOP_ONLY : surface == Surface.BOTTOM_ONLY);
    }
}
