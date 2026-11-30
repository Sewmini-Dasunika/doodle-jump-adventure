package com.adventureplatformer.engine;
import com.adventureplatformer.model.GameConfig;

/** Upward-only scrolling camera; never alters world positions. */
public final class Camera {
    private double top;
    public void follow(double playerY){top=Math.min(top,playerY-GameConfig.VIEWPORT_HEIGHT*0.40);}
    public double top(){return top;}
    public double screenY(double worldY){return worldY-top;}
    public void reset(){top=0;}
    public void restore(double savedTop){top=savedTop;}
}
