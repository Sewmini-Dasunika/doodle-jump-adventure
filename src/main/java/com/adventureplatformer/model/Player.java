package com.adventureplatformer.model;

/** Mutable world-space player; coordinates denote the upper-left corner. */
public final class Player {
    private double x, y, vx, vy;
    public Player(double x, double y) { setPosition(x,y); }
    public double x(){return x;}
    public double y(){return y;}
    public double vx(){return vx;}
    public double vy(){return vy;}
    public int width(){return GameConfig.PLAYER_WIDTH;}
    public int height(){return GameConfig.PLAYER_HEIGHT;}
    public double bottom(){return y+height();}
    public void setPosition(double x,double y){this.x=x;this.y=y;}
    public void setVelocity(double vx,double vy){this.vx=vx;this.vy=vy;}
}
