package com.adventureplatformer.analytics;
import com.adventureplatformer.model.World;
import com.adventureplatformer.engine.ClassicGame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class AnalyticsTest {
    @TempDir Path dir;
    private Session row(World w,String outcome,int score){return new Session(UUID.randomUUID(),java.time.Instant.now(),w,outcome,score,1000,2,3,1,2,1,1,1);}
    @Test void serialization(){var s=row(World.SKY,"COMPLETE",1000);assertEquals(s,Session.decode(s.encode()));}
    @Test void invalidRow(){assertThrows(IllegalArgumentException.class,()->Session.decode("bad"));}
    @Test void localRoundTrip() throws Exception {var store=new SessionStore(dir.resolve("sessions.tsv"));var s=row(World.SKY,"COMPLETE",1000);assertTrue(store.load().isEmpty());store.append(s);store.append(s);assertEquals(List.of(s),store.load());}
    @Test void aggregation(){var a=AnalyticsSummary.of(List.of(row(World.CLASSIC,"FAILED",100),row(World.SKY,"COMPLETE",1000),row(World.SKY,"FAILED",400)),1);assertEquals(3,a.games());assertEquals(1000,a.highest());assertEquals(500,a.average());assertEquals(50,a.completionRate());assertEquals(3000,a.durationMs());assertEquals(6,a.gems());}
    @Test void empty(){var a=AnalyticsSummary.of(List.of(),0);assertEquals(0,a.games());assertEquals(0,a.average());assertEquals(0,a.completionRate());}
    @Test void menuFinalizesOnlyOnce(){var game=new ClassicGame(42);var rows=new ArrayList<Session>();game.setSessionSink(rows::add);game.step(0,1.0/60);game.openMenu();game.openMenu();game.finishAttempt();assertEquals(1,rows.size());assertEquals("ABANDONED",rows.get(0).outcome());assertEquals(17,rows.get(0).durationMs());}
    @Test void worldSwitchKeepsPreviousWorld(){var game=new ClassicGame(42);var rows=new ArrayList<Session>();game.setSessionSink(rows::add);game.step(0,1.0/60);game.selectWorld(World.SKY);assertEquals(World.CLASSIC,rows.get(0).world());}
    @Test void countsSuccessfulActions(){var game=new ClassicGame(42);var rows=new ArrayList<Session>();game.setSessionSink(rows::add);for(int i=0;i<20;i++)game.step(0,1.0/60);game.step(0,1.0/60,true,false,true);game.step(0,1.0/60,false,true,false);game.finishAttempt();assertEquals(1,rows.get(0).gravitySwitches());assertEquals(1,rows.get(0).clones());assertEquals(1,rows.get(0).rewinds());}
}
