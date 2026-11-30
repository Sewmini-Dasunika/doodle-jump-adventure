package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
class CampaignTest {
    @TempDir Path directory;
    @Test void unlocksInOrder(){CampaignProgress p=new CampaignProgress(0);assertTrue(p.unlocked(World.SKY));assertFalse(p.unlocked(World.FOREST));assertFalse(p.complete(World.LAVA));assertTrue(p.complete(World.SKY));assertTrue(p.unlocked(World.FOREST));assertFalse(p.complete(World.SKY));assertTrue(p.complete(World.FOREST));assertTrue(p.complete(World.LAVA));assertTrue(p.complete(World.COSMIC));assertTrue(p.finished());}
    @Test void missionNeedsBothGoals(){Mission m=Mission.forWorld(World.SKY);assertFalse(m.achieved(999,3));assertFalse(m.achieved(1000,2));assertTrue(m.achieved(1000,3));assertFalse(Mission.forWorld(World.CLASSIC).achieved(99999,999));}
    @Test void localSaveRoundTrip() throws Exception {ProgressStore s=new ProgressStore(directory.resolve("nested/progress.txt"));assertEquals(0,s.load());s.save(2);assertEquals(2,s.load());s.save(4);assertEquals(4,s.load());}
    @Test void rejectsCorruptSave() throws Exception {Path p=directory.resolve("progress.txt");Files.writeString(p,"v1:9");assertThrows(java.io.IOException.class,()->new ProgressStore(p).load());}
    @Test void difficultyBounded(){DifficultyManager d=new DifficultyManager();for(int i=0;i<4;i++)d.success();assertEquals(DifficultyManager.Level.NORMAL,d.level());d.success();assertEquals(DifficultyManager.Level.HARD,d.level());for(int i=0;i<20;i++)d.struggle();assertEquals(DifficultyManager.Level.EASY,d.level());d.reset();assertEquals(DifficultyManager.Level.NORMAL,d.level());}
    @Test void routesStayReachable(){for(World w:World.values())for(var level:DifficultyManager.Level.values())for(int seed=0;seed<10;seed++){PlatformGenerator g=new PlatformGenerator(seed,w);Platform p=new Platform(195,695);for(int i=0;i<100;i++){Platform n=g.next(p,level);assertTrue(Reachability.reachable(p,n,w.wind()));p=n;}}}
    @Test void lockedWorldCannotBeSelectedFromMenu(){ClassicGame g=new ClassicGame(2);g.openMenu();assertFalse(g.trySelectWorld(World.COSMIC));assertTrue(g.menu());assertTrue(g.trySelectWorld(World.SKY));assertFalse(g.menu());}
    @Test void gemCannotBeCollectedTwiceAfterRewind(){ClassicGame g=new ClassicGame(2);g.selectWorld(World.SKY);Gem gem=g.gems().get(0);g.player().setPosition(gem.x(),gem.y());g.player().setVelocity(0,0);g.step(0,GameConfig.FIXED_DT_SECONDS);assertEquals(1,g.collected());g.step(0,GameConfig.FIXED_DT_SECONDS,false,true,false);g.step(0,GameConfig.FIXED_DT_SECONDS);assertEquals(1,g.collected());}
    @Test void campaignCompletesAndFreezes(){CampaignProgress p=new CampaignProgress(0);int[] saved={0};ClassicGame g=new ClassicGame(2,p,n->saved[0]=n);g.trySelectWorld(World.SKY);for(int i=0;i<3;i++){Gem gem=g.gems().get(0);g.player().setPosition(gem.x(),gem.y());g.player().setVelocity(0,0);g.step(0,GameConfig.FIXED_DT_SECONDS);}g.player().setPosition(200,-500);g.player().setVelocity(0,0);g.step(0,GameConfig.FIXED_DT_SECONDS);assertTrue(g.completed());assertEquals(1,saved[0]);assertTrue(p.unlocked(World.FOREST));double time=g.environment().time();g.step(0,GameConfig.FIXED_DT_SECONDS);assertEquals(time,g.environment().time());}
}
