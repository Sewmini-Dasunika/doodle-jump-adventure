package com.adventureplatformer.engine;

import com.adventureplatformer.model.*;
import com.adventureplatformer.controller.InputState;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AbilitySystemTest {
    private static final double DT = GameConfig.FIXED_DT_SECONDS;
    @Test void reversedGravityAcceleratesUpward() {
        Player p = new Player(100, 200);
        PhysicsEngine.step(p, 0, DT, List.of(), GravityDirection.UP);
        assertTrue(p.vy() < 0); assertTrue(p.y() < 200);
    }
    @Test void undersideLandingBouncesDownward() {
        Player p = new Player(100, 120); p.setVelocity(0, -900);
        assertTrue(PhysicsEngine.step(p, 0, DT, List.of(new Platform(90, 100)), GravityDirection.UP));
        assertEquals(114, p.y(), 1e-9); assertEquals(650, p.vy(), 1e-9);
    }
    @Test void oneWaySurfaceRespectsGravity() {
        Player p = new Player(100, 120); p.setVelocity(0, -900);
        assertFalse(PhysicsEngine.step(p, 0, DT, List.of(new Platform(90,100,90,14,Platform.Surface.TOP_ONLY)), GravityDirection.UP));
        p.setPosition(100,50); p.setVelocity(0,900);
        assertFalse(PhysicsEngine.step(p,0,DT,List.of(new Platform(90,100,90,14,Platform.Surface.BOTTOM_ONLY)),GravityDirection.DOWN));
    }
    @Test void gravityEnergyAndCooldownAreBounded() {
        AbilitySystem a = new AbilitySystem(); assertTrue(a.toggleGravity());
        for(int i=0;i<AbilitySystem.GRAVITY_TICKS;i++) a.finishForward();
        assertEquals(GravityDirection.DOWN,a.gravity()); assertEquals(0,a.gravityFraction(),1e-9);
        assertFalse(a.toggleGravity());
        for(int i=0;i<AbilitySystem.GRAVITY_COOLDOWN_TICKS;i++){a.beginForward(false);a.finishForward();}
        assertTrue(a.toggleGravity());
    }
    @Test void historyIsBoundedAndNewestFirst() {
        PlayerHistory h=new PlayerHistory(3);
        for(int i=0;i<5;i++)h.record(new PlayerSnapshot(i,0,0,0,GravityDirection.DOWN,0));
        assertEquals(3,h.size()); assertEquals(4,h.pop().x(),1e-9);
        assertEquals(3,h.pop().x(),1e-9);assertEquals(2,h.pop().x(),1e-9);assertNull(h.pop());
    }
    @Test void rewindRestoresPlayerCameraAndKeepsScore() {
        ClassicGame game=new ClassicGame(1);
        game.player().setPosition(100,200);game.player().setVelocity(12,-100);
        double top=game.camera().top(); game.step(1,DT);int score=game.score();
        assertTrue(game.camera().top()<top);game.step(0,DT,false,true,false);
        assertEquals(100,game.player().x(),1e-9);assertEquals(200,game.player().y(),1e-9);
        assertEquals(12,game.player().vx(),1e-9);assertEquals(-100,game.player().vy(),1e-9);
        assertEquals(top,game.camera().top(),1e-9);assertEquals(score,game.score());
    }
    @Test void emptyHistoryStopsUntilReleaseAndDoesNotRefundEnergy() {
        ClassicGame game=new ClassicGame(2);game.step(0,DT);game.step(0,DT,false,true,false);
        double energy=game.abilities().rewindFraction();
        game.step(0,DT,false,true,false);game.step(0,DT,false,true,false);
        assertFalse(game.abilities().rewinding());assertEquals(energy,game.abilities().rewindFraction(),1e-9);
        game.step(0,DT);game.step(0,DT,false,true,false);assertTrue(game.abilities().rewinding());
    }
    @Test void cloneCopiesFramesInChronologicalOrderAndExpires() {
        PlayerSnapshot first=new PlayerSnapshot(1,2,0,0,GravityDirection.DOWN,0);
        PlayerSnapshot second=new PlayerSnapshot(3,4,0,0,GravityDirection.UP,0);
        ShadowClone c=new ShadowClone(List.of(first,second));assertEquals(first,c.current());
        c.advance();assertEquals(second,c.current());c.advance();assertFalse(c.active());assertNull(c.current());
    }
    @Test void cloneSwitchAndCooldownAndRewindCancellation() {
        ClassicGame game=new ClassicGame(4);
        for(int i=0;i<16;i++)game.step(0,DT);
        game.step(0,DT,false,false,true);
        assertNotNull(game.abilities().ghost());assertTrue(game.cloneSwitchActive());
        int cooldown=game.abilities().cloneCooldownTicks();
        game.step(0,DT,false,true,false);assertNull(game.abilities().ghost());
        assertEquals(cooldown,game.abilities().cloneCooldownTicks());assertFalse(game.abilities().summonClone());
    }
    @Test void rewindCanRecoverFromGameOverAndRestartClearsState() {
        ClassicGame game=new ClassicGame(3);game.step(0,DT);
        game.player().setPosition(0,800);game.step(0,DT);assertTrue(game.gameOver());
        game.step(0,DT,false,true,false);game.step(0,DT,false,true,false);
        assertFalse(game.gameOver());assertTrue(game.player().y()<750);
        game.restart();assertEquals(0,game.abilities().historySize());assertEquals(1,game.abilities().rewindFraction(),1e-9);
        assertEquals(GravityDirection.DOWN,game.abilities().gravity());assertNull(game.abilities().ghost());
    }
    @Test void abilityInputEdgesAndFocusClear() {
        InputState i=new InputState();i.setGravityKeyDown(true);i.setGravityKeyDown(true);
        assertTrue(i.consumeGravityRequest());assertFalse(i.consumeGravityRequest());
        i.setGravityKeyDown(false);i.setGravityKeyDown(true);assertTrue(i.consumeGravityRequest());
        i.setCloneKeyDown(true);i.setRewindHeld(true);i.clearHeldInputs();
        assertFalse(i.consumeCloneRequest());assertFalse(i.isRewindHeld());
    }
}
