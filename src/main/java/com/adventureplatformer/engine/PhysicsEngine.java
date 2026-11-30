package com.adventureplatformer.engine;

import com.adventureplatformer.model.*;
import java.util.List;

public final class PhysicsEngine {
    private PhysicsEngine() {}
    public static boolean step(Player p, int direction, double dt, List<Platform> platforms) {
        return step(p, direction, dt, platforms, GravityDirection.DOWN);
    }
    public static boolean step(Player p, int direction, double dt, List<Platform> platforms,
                               GravityDirection gravity) {
        if (!Double.isFinite(dt) || dt <= 0) throw new IllegalArgumentException("Invalid timestep");
        double oldX = p.x(), oldY = p.y();
        double vx = Integer.signum(direction) * GameConfig.PLAYER_SPEED_X;
        double vy = p.vy() + gravity.sign() * GameConfig.GRAVITY * dt;
        double x = Math.max(0, Math.min(GameConfig.VIEWPORT_WIDTH - p.width(), oldX + vx * dt));
        p.setVelocity(vx, vy);
        p.setPosition(x, oldY + vy * dt);
        Platform hit = CollisionManager.landing(p, oldX, oldY, platforms, gravity);
        if (hit == null) return false;
        p.setPosition(x, gravity == GravityDirection.DOWN ? hit.y() - p.height() : hit.bottom());
        p.setVelocity(vx, gravity.sign() * GameConfig.BOUNCE_VELOCITY);
        return true;
    }
}
