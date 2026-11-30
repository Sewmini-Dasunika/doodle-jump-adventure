package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;

/** Conservative center-to-center reachability with fixed-step gravity and worst-case wind. */
public final class Reachability {
    private Reachability(){}
    public static boolean reachable(Platform from, Platform to, double maxWind){
        double gap=from.y()-to.y();
        if(gap<=0 || to.x()<0 || to.x()+to.width()>GameConfig.VIEWPORT_WIDTH || !to.supports(GravityDirection.DOWN))return false;
        double y=0, v=GameConfig.BOUNCE_VELOCITY, dt=GameConfig.FIXED_DT_SECONDS;
        for(int tick=1;tick<=GameConfig.TARGET_UPS*2;tick++){
            double old=y;v+=GameConfig.GRAVITY*dt;y+=v*dt;
            if(v>0 && old<=-gap && y>=-gap){
                double travel=(tick-1)*dt*Math.max(0,GameConfig.PLAYER_SPEED_X-Math.abs(maxWind));
                double shift=Math.abs((from.x()+from.width()/2.0)-(to.x()+to.width()/2.0));
                return shift+8<=travel;
            }
        }
        return false;
    }
}
