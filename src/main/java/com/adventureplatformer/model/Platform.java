package com.adventureplatformer.model;

/** Immutable standard one-way platform in world coordinates. */
public record Platform(double x, double y, int width, int height) {
    public Platform(double x,double y){this(x,y,GameConfig.PLATFORM_WIDTH,GameConfig.PLATFORM_HEIGHT);}
    public Platform { if (!Double.isFinite(x)||!Double.isFinite(y)||width<=0||height<=0) throw new IllegalArgumentException("Invalid platform"); }
}
