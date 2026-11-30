package com.adventureplatformer.analytics;
import com.adventureplatformer.model.World;
import java.time.Instant;
import java.util.UUID;

/** EDT-owned counters, deliberately not rewound. */
public final class Attempt {
    private double seconds;
    private int landings,falls,gravity,rewinds,clones,changes;
    public void tick(double dt){seconds+=dt;}
    public void landing(){landings++;}
    public void fall(){falls++;}
    public void gravity(){gravity++;}
    public void rewind(){rewinds++;}
    public void cloneUsed(){clones++;}
    public void difficultyChanged(){changes++;}
    public Session finish(World world,String outcome,int score,int gems){
        return new Session(UUID.randomUUID(),Instant.now(),world,outcome,score,Math.round(seconds*1000),gems,landings,falls,gravity,rewinds,clones,changes);
    }
}
