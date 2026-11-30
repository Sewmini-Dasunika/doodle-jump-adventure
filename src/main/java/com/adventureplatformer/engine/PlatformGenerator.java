package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;
import java.util.Random;

/** Seeded safe route; optional dynamic platforms are generated separately. */
public final class PlatformGenerator {
    private final Random random;
    private final World world;
    public PlatformGenerator(long seed){this(seed,World.CLASSIC);}
    public PlatformGenerator(long seed,World world){random=new Random(seed);this.world=world;}
    public Platform next(Platform previous){return next(previous,DifficultyManager.Level.NORMAL);}
    public Platform next(Platform previous,DifficultyManager.Level level){
        int adjustment=level==DifficultyManager.Level.EASY?-12:level==DifficultyManager.Level.HARD?8:0;
        int width=level==DifficultyManager.Level.EASY?110:level==DifficultyManager.Level.HARD?80:GameConfig.PLATFORM_WIDTH;
        int shift=world.maxShift()+adjustment;
        for(int attempt=0;attempt<12;attempt++){
            double x=Math.max(0,Math.min(GameConfig.VIEWPORT_WIDTH-width,
                    previous.x()+random.nextInt(2*shift+1)-shift));
            Platform candidate=new Platform(x,previous.y()-world.minGap()-adjustment-random.nextInt(world.maxGap()-world.minGap()+1),width,GameConfig.PLATFORM_HEIGHT);
            if(Reachability.reachable(previous,candidate,world.wind()))return candidate;
        }
        Platform fallback=new Platform(Math.max(0,Math.min(GameConfig.VIEWPORT_WIDTH-width,previous.x())),previous.y()-70,width,GameConfig.PLATFORM_HEIGHT);
        if(!Reachability.reachable(previous,fallback,world.wind()))throw new IllegalStateException("No safe fallback");
        return fallback;
    }
}
