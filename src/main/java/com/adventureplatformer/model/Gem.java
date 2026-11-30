package com.adventureplatformer.model;
public record Gem(double x,double y) {
    public boolean overlaps(Player p){return p.x()<x+14 && p.x()+p.width()>x && p.y()<y+14 && p.y()+p.height()>y;}
}
