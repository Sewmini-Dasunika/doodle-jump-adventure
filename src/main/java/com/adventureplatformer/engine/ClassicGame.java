package com.adventureplatformer.engine;
import com.adventureplatformer.model.*;
import java.util.ArrayList;
import java.util.List;

/** Owns classic gameplay state, independent of Swing and wall-clock time. */
public final class ClassicGame {
    private final List<Platform> platforms=new ArrayList<>();
    private final Camera camera=new Camera();
    private final long seed;
    private PlatformGenerator generator;
    private Player player;
    private Platform highest;
    private double startY;
    private int score;
    private boolean gameOver;
    public ClassicGame(long seed){this.seed=seed;restart();}
    public void restart(){
        generator=new PlatformGenerator(seed); camera.reset(); platforms.clear(); score=0; gameOver=false;
        highest=new Platform((GameConfig.VIEWPORT_WIDTH-GameConfig.PLATFORM_WIDTH)/2.0,GameConfig.VIEWPORT_HEIGHT-55);
        platforms.add(highest);
        player=new Player(highest.x()+(highest.width()-GameConfig.PLAYER_WIDTH)/2.0,highest.y()-GameConfig.PLAYER_HEIGHT);
        player.setVelocity(0,GameConfig.BOUNCE_VELOCITY);startY=player.y();fill();
    }
    private void fill(){while(highest.y()>camera.top()-120){highest=generator.next(highest);platforms.add(highest);}}
    public void step(int direction,double dt){
        if(gameOver)return;
        PhysicsEngine.step(player,direction,dt,platforms);
        camera.follow(player.y());score=Math.max(score,(int)Math.max(0,startY-player.y()));
        if(camera.screenY(player.y())>GameConfig.VIEWPORT_HEIGHT){gameOver=true;return;}
        fill();platforms.removeIf(p->p.y()>camera.top()+GameConfig.VIEWPORT_HEIGHT+100);
    }
    public Player player(){return player;}
    public Camera camera(){return camera;}
    public List<Platform> platforms(){return List.copyOf(platforms);}
    public int score(){return score;}
    public boolean gameOver(){return gameOver;}
}
