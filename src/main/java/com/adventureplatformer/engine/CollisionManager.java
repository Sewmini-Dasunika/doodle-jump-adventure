package com.adventureplatformer.engine;

import com.adventureplatformer.model.*;
import java.util.List;

/** Swept one-way collision against the face opposing gravity. */
public final class CollisionManager {
    private CollisionManager() {}
    public static Platform landing(Player p, double oldX, double oldY, List<Platform> platforms) {
        return landing(p, oldX, oldY, platforms, GravityDirection.DOWN);
    }
    public static Platform landing(Player p, double oldX, double oldY, List<Platform> platforms,
                                   GravityDirection gravity) {
        boolean down = gravity == GravityDirection.DOWN;
        double before = oldY + (down ? p.height() : 0);
        double after = p.y() + (down ? p.height() : 0);
        double travel = after - before;
        if (p.vy() * gravity.sign() <= 0 || travel * gravity.sign() <= 0) return null;
        Platform hit = null;
        double earliest = Double.POSITIVE_INFINITY;
        for (Platform platform : platforms) {
            if (!platform.supports(gravity)) continue;
            double face = down ? platform.y() : platform.bottom();
            double t = (face - before) / travel;
            if (t < 0 || t > 1 || t >= earliest) continue;
            double x = oldX + (p.x() - oldX) * t;
            if (x + p.width() > platform.x() && x < platform.x() + platform.width()) {
                hit = platform;
                earliest = t;
            }
        }
        return hit;
    }
}
