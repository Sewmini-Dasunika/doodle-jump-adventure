package com.adventureplatformer.custom;

import com.adventureplatformer.custom.CustomLevel.*;
import com.adventureplatformer.engine.*;
import com.adventureplatformer.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class CustomLevelTest {
    @Test void exampleHasValidRoute(){assertTrue(CustomLevel.example().validate().isEmpty());}
    @Test void jsonRoundTrip(){var level=CustomLevel.example();assertEquals(level,LevelJson.decode(LevelJson.encode(level)));}
    @Test void fileRoundTrip(@TempDir Path dir)throws Exception{var path=dir.resolve("level.json");LevelJson.save(path,CustomLevel.example());assertEquals(CustomLevel.example(),LevelJson.load(path));}
    @Test void rejectsMalformedAndWrongVersion(){String json=LevelJson.encode(CustomLevel.example());assertThrows(IllegalArgumentException.class,()->LevelJson.decode(json+" trailing"));assertThrows(IllegalArgumentException.class,()->LevelJson.decode(json.replace("\"version\": 1","\"version\": 2")));assertThrows(IllegalArgumentException.class,()->LevelJson.decode(json.replace("\"version\": 1","\"version\": 1, \"version\": 1")));}
    @Test void rejectsMissingSpawn(){var l=CustomLevel.example();assertFalse(new CustomLevel(l.name(),l.theme(),l.items().stream().filter(i->i.kind()!=Kind.SPAWN).toList()).validate().isEmpty());}
    @Test void rejectsOutOfBounds(){var l=CustomLevel.example();var items=new ArrayList<>(l.items());items.add(new Item(Kind.STATIC,470,500,90));assertFalse(new CustomLevel(l.name(),l.theme(),items).validate().isEmpty());}
    @Test void rejectsUnreachableGoal(){var l=CustomLevel.example();var items=l.items().stream().filter(i->i.kind()==Kind.SPAWN||i.kind()==Kind.GOAL||i.kind()==Kind.STATIC&&(i.y()==690||i.y()==95)).toList();assertFalse(new CustomLevel(l.name(),l.theme(),items).validate().isEmpty());}
    @Test void customCompletionDoesNotUnlockOrRecord(){var progress=new CampaignProgress(0);var g=new ClassicGame(7,progress,n->fail("custom save"));g.setSessionSink(s->fail("custom analytics"));g.startCustom(CustomLevel.example());Platform goal=g.customLevel().markerPlatform(Kind.GOAL);g.player().setPosition(goal.x()+10,goal.y()-GameConfig.PLAYER_HEIGHT-1);g.player().setVelocity(0,200);g.step(0,GameConfig.FIXED_DT_SECONDS);assertTrue(g.completed());assertEquals(0,progress.completed());g.openMenu();assertTrue(g.trySelectWorld(World.SKY));assertNull(g.customLevel());}
    @Test void customRestartRestoresObjectsAndNoGeneration(){var g=new ClassicGame(7);var l=CustomLevel.example();g.startCustom(l);int count=g.platforms().size();for(int i=0;i<100;i++)g.step(0,GameConfig.FIXED_DT_SECONDS);assertEquals(count,g.platforms().size());g.restart();assertEquals(count,g.platforms().size());assertEquals(l.items().stream().filter(i->i.kind()==Kind.GEM).count(),g.gems().size());assertFalse(g.gameOver());}
    @Test void customHazardTriggersGameOver(){var g=new ClassicGame(7);g.startCustom(CustomLevel.example());g.player().setPosition(25,605);g.player().setVelocity(0,0);g.step(0,GameConfig.FIXED_DT_SECONDS);assertTrue(g.gameOver());}
    @Test void fullExampleRouteCompletesWithOrdinaryGravity(){
        var g=new ClassicGame(7);var level=CustomLevel.example();g.startCustom(level);
        var route=level.items().stream().filter(i->i.kind()==Kind.STATIC).sorted(Comparator.comparingInt(Item::y).reversed()).toList();int target=1;
        for(int tick=0;tick<2000&&!g.completed()&&!g.gameOver();tick++){
            var t=route.get(Math.min(target,route.size()-1));double dx=t.x()+t.width()/2.0-(g.player().x()+16);int direction=Math.abs(dx)<3?0:dx>0?1:-1;
            g.step(direction,GameConfig.FIXED_DT_SECONDS);
            if(Math.abs(g.player().bottom()-t.y())<0.001&&g.player().vy()<0)target++;
        }
        assertTrue(g.completed());assertFalse(g.gameOver());assertEquals(0,g.progress().completed());
    }
}
