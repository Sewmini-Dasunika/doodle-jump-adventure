package com.adventureplatformer.model;

/** World-specific baseline settings; adaptive difficulty is a later layer. */
public enum World {
    CLASSIC("Classic",65,95,75,0,0),
    SKY("Sky Kingdom",65,88,70,35,0),
    FOREST("Enchanted Forest",68,95,75,20,0),
    LAVA("Lava Realm",70,100,80,0,24),
    COSMIC("Cosmic Dimension",75,105,85,30,0);
    private final String title;
    private final int minGap,maxGap,maxShift;
    private final double wind,lavaSpeed;
    World(String title,int minGap,int maxGap,int maxShift,double wind,double lavaSpeed){
        this.title=title;this.minGap=minGap;this.maxGap=maxGap;this.maxShift=maxShift;this.wind=wind;this.lavaSpeed=lavaSpeed;
    }
    public String title(){return title;}
    public int minGap(){return minGap;}
    public int maxGap(){return maxGap;}
    public int maxShift(){return maxShift;}
    public double wind(){return wind;}
    public double lavaSpeed(){return lavaSpeed;}
}
