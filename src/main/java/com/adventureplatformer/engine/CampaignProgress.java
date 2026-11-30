package com.adventureplatformer.engine;
import com.adventureplatformer.model.World;

/** In-memory progression; persisted separately from the simulation. */
public final class CampaignProgress {
    private int completed;
    public CampaignProgress(int completed){this.completed=Math.max(0,Math.min(4,completed));}
    public int completed(){return completed;}
    public boolean unlocked(World w){return w.ordinal()<=completed+1;}
    public boolean complete(World w){if(w.ordinal()==completed+1){completed++;return true;}return false;}
    public boolean finished(){return completed==4;}
}
