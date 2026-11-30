package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;
import java.util.Random;

/** Seeded safe route; optional dynamic platforms are generated separately. */
public final class PlatformGenerator {
    private final Random random;
    private final World world;
    public PlatformGenerator(long seed){this(seed,World.CLASSIC);}
    public PlatformGenerator(long seed,World world){random=new Random(seed);this.world=world;}
    public Platform next(Platform previous){
        for(int attempt=0;attempt<12;attempt++){
            double x=Math.max(0,Math.min(GameConfig.VIEWPORT_WIDTH-GameConfig.PLATFORM_WIDTH,
                    previous.x()+random.nextInt(2*world.maxShift()+1)-world.maxShift()));
            Platform candidate=new Platform(x,previous.y()-world.minGap()-random.nextInt(world.maxGap()-world.minGap()+1));
            if(Reachability.reachable(previous,candidate,world.wind()))return candidate;
        }
        Platform fallback=new Platform(Math.max(0,Math.min(GameConfig.VIEWPORT_WIDTH-GameConfig.PLATFORM_WIDTH,previous.x())),previous.y()-70);
        if(!Reachability.reachable(previous,fallback,world.wind()))throw new IllegalStateException("No safe fallback");
        return fallback;
    }
}
