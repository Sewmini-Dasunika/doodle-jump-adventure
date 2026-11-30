package com.adventureplatformer.engine;

/** Bounded, hysteretic adaptation; only future platform generation uses this value. */
public final class DifficultyManager {
    public enum Level { EASY, NORMAL, HARD }
    private Level level = Level.NORMAL;
    private int good, bad;
    public Level level(){return level;}
    public void success(){bad=0;if(++good>=5){level=Level.values()[Math.min(2,level.ordinal()+1)];good=0;}}
    public void struggle(){good=0;if(++bad>=2){level=Level.values()[Math.max(0,level.ordinal()-1)];bad=0;}}
    public void reset(){level=Level.NORMAL;good=bad=0;}
}
