package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;
import com.adventureplatformer.controller.InputState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class WorldSystemsTest {
    static final double DT=GameConfig.FIXED_DT_SECONDS;
    @Test void deterministicSafePaths(){
        for(World world:World.values())for(int seed=0;seed<100;seed++){
            PlatformGenerator a=new PlatformGenerator(seed,world),b=new PlatformGenerator(seed,world);
            Platform p=new Platform(195,695);
            for(int i=0;i<100;i++){Platform n=a.next(p);assertEquals(n,b.next(p));assertTrue(Reachability.reachable(p,n,world.wind()));p=n;}
        }
    }
    @Test void rejectsImpossibleGap(){assertFalse(Reachability.reachable(new Platform(100,700),new Platform(100,400),0));}
    @Test void movingPlatformStaysInBounds(){DynamicPlatform p=new DynamicPlatform(new Platform(0,100),DynamicPlatform.Kind.MOVING,0);assertNotEquals(p.at(0),p.at(1));for(int i=0;i<100;i++){Platform n=p.at(i);assertTrue(n.x()>=0&&n.x()+n.width()<=480);}}
    @Test void fadingPlatformReturns(){DynamicPlatform p=new DynamicPlatform(new Platform(100,100),DynamicPlatform.Kind.DISAPPEARING,0);p.contact(1);assertNull(p.at(2));assertNotNull(p.at(3));}
    @Test void lavaHasGracePeriodAndKills(){EnvironmentSystem e=new EnvironmentSystem(World.LAVA);double start=e.lavaY();e.advance(5);assertEquals(start,e.lavaY());e.advance(10);assertTrue(e.lavaY()<start);assertTrue(e.hits(new Player(100,e.lavaY()),new Camera()));}
    @Test void stormAndRockWarning(){EnvironmentSystem e=new EnvironmentSystem(World.COSMIC);assertTrue(e.rockWarning());e.advance(3);assertFalse(e.rockWarning());assertTrue(e.hits(new Player(e.rockX(),e.rockScreenY()),new Camera()));e.advance(7);assertTrue(e.storm());}
    @Test void worldSelectionAndRestart(){ClassicGame g=new ClassicGame(1);g.selectWorld(World.FOREST);assertFalse(g.dynamicPlatforms().isEmpty());g.step(0,DT);g.restart();assertEquals(World.FOREST,g.world());assertEquals(0,g.environment().time());assertEquals(0,g.score());}
    @Test void menuAndRewindFreezeEnvironment(){ClassicGame g=new ClassicGame(2);g.selectWorld(World.SKY);g.step(0,DT);double time=g.environment().time();g.step(0,DT,false,true,false);assertEquals(time,g.environment().time());g.openMenu();g.step(0,DT);assertEquals(time,g.environment().time());}
    @Test void worldKeySuppressesRepeat(){InputState i=new InputState();i.setWorldKey(1,true);assertEquals(1,i.consumeWorldRequest());i.setWorldKey(1,true);assertEquals(-1,i.consumeWorldRequest());i.setWorldKey(1,false);i.setWorldKey(1,true);assertEquals(1,i.consumeWorldRequest());}
}
