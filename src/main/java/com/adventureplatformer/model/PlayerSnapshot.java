package com.adventureplatformer.model;

/** Immutable player state; ability resources and score deliberately are not recorded. */
public record PlayerSnapshot(double x, double y, double vx, double vy,
                             GravityDirection gravity, double cameraTop) {
    public static PlayerSnapshot capture(Player player, GravityDirection gravity, double cameraTop) {
        return new PlayerSnapshot(player.x(), player.y(), player.vx(), player.vy(), gravity, cameraTop);
    }
    public void restore(Player player) {
        player.setPosition(x, y);
        player.setVelocity(vx, vy);
    }
}
