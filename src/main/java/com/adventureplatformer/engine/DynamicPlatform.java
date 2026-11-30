package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;

/** Optional platform; never required by the validated static route. */
public final class DynamicPlatform {
    public enum Kind { MOVING, DISAPPEARING }
    private final Platform anchor;
    private final Kind kind;
    private final double phase;
    private double hiddenUntil;
    public DynamicPlatform(Platform anchor,Kind kind,double phase){this.anchor=anchor;this.kind=kind;this.phase=phase;}
    public Platform at(double time){
        if(kind==Kind.DISAPPEARING && time<hiddenUntil)return null;
        double x=anchor.x();
        if(kind==Kind.MOVING)x=Math.max(0,Math.min(GameConfig.VIEWPORT_WIDTH-anchor.width(),x+35*Math.sin(time*1.8+phase)));
        return new Platform(x,anchor.y(),anchor.width(),anchor.height(),anchor.surface());
    }
    public void contact(double time){if(kind==Kind.DISAPPEARING)hiddenUntil=time+2;}
    public double y(){return anchor.y();}
    public Kind kind(){return kind;}
}
