package com.adventureplatformer.engine;

import com.adventureplatformer.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ClassicGameTest {
    private static final double DT=GameConfig.FIXED_DT_SECONDS;
    @Test void playerMovesAndClamps(){
        Player p=new Player(1,0); PhysicsEngine.step(p,-1,DT,List.of());
        assertEquals(0,p.x(),1e-9); assertTrue(p.vy()>0);
    }
    @Test void fallingPlayerBouncesOnPlatform(){
        Player p=new Player(100,50);p.setVelocity(0,900);
        assertTrue(PhysicsEngine.step(p,0,DT,List.of(new Platform(90,100))));
        assertEquals(60,p.y(),1e-9);assertEquals(GameConfig.BOUNCE_VELOCITY,p.vy(),1e-9);
    }
    @Test void risingPlayerPassesThroughPlatform(){
        Player p=new Player(100,105);p.setVelocity(0,-650);
        assertFalse(PhysicsEngine.step(p,0,DT,List.of(new Platform(90,100))));
        assertTrue(p.y()<105);
    }
    @Test void cameraNeverScrollsDown(){
        Camera c=new Camera();c.follow(200);assertEquals(-100,c.top(),1e-9);
        c.follow(400);assertEquals(-100,c.top(),1e-9);
    }
    @Test void generatedPathUsesConservativeGaps(){
        for(int seed=0;seed<50;seed++){
            PlatformGenerator g=new PlatformGenerator(seed);Platform p=new Platform(200,700);
            for(int i=0;i<100;i++){
                Platform next=g.next(p);double gap=p.y()-next.y();
                assertTrue(gap>=65&&gap<=95);assertTrue(Math.abs(next.x()-p.x())<=75);
                assertTrue(next.x()>=0&&next.x()+next.width()<=480);p=next;
            }
        }
    }
    @Test void gameOverAndRestart(){
        ClassicGame game=new ClassicGame(42);game.player().setPosition(0,800);
        game.step(0,DT);assertTrue(game.gameOver());game.restart();
        assertFalse(game.gameOver());assertEquals(0,game.score());assertEquals(0,game.camera().top(),1e-9);
    }
    @Test void scoreTracksMaximumHeight(){
        ClassicGame game=new ClassicGame(42);for(int i=0;i<20;i++)game.step(0,DT);
        assertTrue(game.score()>0);int score=game.score();game.step(0,DT);assertTrue(game.score()>=score);
    }
}
