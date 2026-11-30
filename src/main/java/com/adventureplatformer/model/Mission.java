package com.adventureplatformer.model;

public record Mission(int score, int gems) {
    public static Mission forWorld(World world){return switch(world){
        case CLASSIC -> new Mission(0,0);
        case SKY -> new Mission(1000,3);
        case FOREST -> new Mission(1500,4);
        case LAVA -> new Mission(2000,5);
        case COSMIC -> new Mission(2500,6);
    };}
    public boolean achieved(int actualScore,int actualGems){return score>0 && actualScore>=score && actualGems>=gems;}
}
