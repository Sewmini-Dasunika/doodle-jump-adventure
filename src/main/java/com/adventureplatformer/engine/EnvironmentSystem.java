package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;

/** Deterministic forward-only environmental clock. Rewind freezes, but does not restore it. */
public final class EnvironmentSystem {
    private final World world;
    private double time;
    public EnvironmentSystem(World world){this.world=world;}
    public void advance(double dt){if(!Double.isFinite(dt)||dt<=0)throw new IllegalArgumentException("Invalid dt");time+=dt;}
    public double time(){return time;}
    public double wind(){return world.wind()*Math.sin(time*0.9);}
    public double lavaY(){return world.lavaSpeed()==0?Double.POSITIVE_INFINITY:GameConfig.VIEWPORT_HEIGHT+120-world.lavaSpeed()*Math.max(0,time-5);}
    public boolean storm(){return world==World.COSMIC && time%14>=9;}
    // A telegraphed falling rock sweeps from the top of the viewport every 8 seconds.
    public double rockX(){return 35+Math.floorMod((long)(time/8)*137,400);}
    public double rockScreenY(){return (time%8-2)*150;}
    public boolean rockEnabled(){return world==World.COSMIC||world==World.LAVA;}
    public boolean rockWarning(){return rockEnabled() && time%8<2;}
    public boolean hits(Player p,Camera camera){
        if(p.y()+p.height()>=lavaY())return true;
        if(!rockEnabled()||rockWarning())return false;
        double y=camera.screenY(p.y()),ry=rockScreenY(),rx=rockX();
        return p.x()<rx+22 && p.x()+p.width()>rx && y<ry+22 && y+p.height()>ry;
    }
}
