package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;
import java.util.Random;

/** Conservative baseline path: consecutive platforms are 65–95 px higher and at most 75 px sideways. */
public final class PlatformGenerator {
    private final Random random;
    public PlatformGenerator(long seed){random=new Random(seed);}
    public Platform next(Platform previous){
        double x=Math.max(0,Math.min(GameConfig.VIEWPORT_WIDTH-GameConfig.PLATFORM_WIDTH,previous.x()+random.nextInt(151)-75));
        return new Platform(x,previous.y()-65-random.nextInt(31));
    }
}
