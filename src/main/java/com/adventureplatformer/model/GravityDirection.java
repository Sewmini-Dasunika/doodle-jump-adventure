package com.adventureplatformer.model;

/** Direction of vertical acceleration and the solid platform face. */
public enum GravityDirection {
    DOWN(1), UP(-1);
    private final int sign;
    GravityDirection(int sign) { this.sign = sign; }
    public int sign() { return sign; }
    public GravityDirection opposite() { return this == DOWN ? UP : DOWN; }
}
