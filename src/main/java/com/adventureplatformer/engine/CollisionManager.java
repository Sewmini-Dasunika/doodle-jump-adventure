package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;
import java.util.List;

/** Sweeps the player's feet across platform tops; upward travel passes through. */
public final class CollisionManager {
    private CollisionManager(){}
    public static Platform landing(Player p,double oldX,double oldY,List<Platform> platforms){
        double before=oldY+p.height(), after=p.bottom();
        if(p.vy()<=0 || after<=before)return null;
        Platform hit=null;
        for(Platform s:platforms){
            if(before>s.y() || after<s.y())continue;
            double fraction=(s.y()-before)/(after-before);
            double x=oldX+(p.x()-oldX)*fraction;
            if(x+p.width()>s.x() && x<s.x()+s.width() && (hit==null||s.y()<hit.y()))hit=s;
        }
        return hit;
    }
}
