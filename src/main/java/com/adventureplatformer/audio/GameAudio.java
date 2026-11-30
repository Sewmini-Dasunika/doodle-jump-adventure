package com.adventureplatformer.audio;

import com.adventureplatformer.engine.ClassicGame;
import com.adventureplatformer.model.*;
import javax.sound.sampled.*;
import java.util.*;
import java.util.concurrent.*;

/** Presentation-only audio. Mixer access is asynchronous and failure is nonfatal. */
public final class GameAudio implements AutoCloseable {
    private final ThreadPoolExecutor worker = new ThreadPoolExecutor(1,1,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(32),r->{Thread t=new Thread(r,"game-audio");t.setDaemon(true);return t;},new ThreadPoolExecutor.DiscardPolicy());
    private final Map<String,Clip> clips=new HashMap<>(); // worker-owned
    private volatile boolean muted,closed;
    private boolean playing,wasMenu=true,wasOver,wasComplete,wasRewind,wasClone;
    private int gems; private double vy; private GravityDirection gravity=GravityDirection.DOWN;
    private long tick=-1;
    private void submit(Runnable r){if(!closed)worker.execute(r);}
    private Clip clip(String name){if(clips.containsKey(name))return clips.get(name);Clip c=null;try(var raw=GameAudio.class.getResourceAsStream("/audio/"+name+".wav")){if(raw!=null){try(var in=AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(raw))){c=AudioSystem.getClip();c.open(in);}}}catch(Exception e){if(c!=null)c.close();c=null;System.err.println("Audio unavailable: "+name);}clips.put(name,c);return c;}
    private void effect(String name){if(!muted)submit(()->{if(muted||closed)return;Clip c=clip(name);if(c!=null){c.stop();c.setFramePosition(0);c.start();}});}
    private void music(boolean active){if(playing==active)return;playing=active;submit(()->{if(closed)return;Clip c=active&&!muted?clip("music"):clips.get("music");if(c==null)return;if(active&&!muted){if(!c.isRunning())c.loop(Clip.LOOP_CONTINUOUSLY);}else c.stop();});}
    public boolean toggleMute(){muted=!muted;if(muted){playing=false;submit(()->clips.values().forEach(c->{if(c!=null)c.stop();}));}return muted;}
    public void observe(ClassicGame game,SimulationState state){
        boolean menu=game.menu(),over=game.gameOver(),complete=game.completed(),rewind=game.abilities().rewinding(),clone=game.abilities().ghost()!=null;
        long now=state.getTickCount();double nextVy=game.player().vy();GravityDirection nextGravity=game.abilities().gravity();int nextGems=game.collected();
        boolean fresh=menu||wasMenu||now<tick;
        music(!muted&&!menu&&!over&&!complete&&state.getMode()==GameModeState.RUNNING);
        if(!fresh){if(over&&!wasOver)effect("fall");if(complete&&!wasComplete)effect("win");if(nextGems>gems)effect("gem");if(nextGravity!=gravity)effect("switch");if(rewind&&!wasRewind)effect("rewind");if(clone&&!wasClone)effect("clone");if(!rewind&&!wasRewind&&nextGravity==gravity&&((gravity==GravityDirection.DOWN&&vy>0&&nextVy<0)||(gravity==GravityDirection.UP&&vy<0&&nextVy>0)))effect("bounce");}
        wasMenu=menu;wasOver=over;wasComplete=complete;wasRewind=rewind;wasClone=clone;gems=nextGems;vy=nextVy;gravity=nextGravity;tick=now;
    }
    public void suspend(){music(false);}
    @Override public void close(){closed=true;worker.getQueue().clear();worker.execute(()->{for(Clip c:clips.values())if(c!=null)c.close();clips.clear();});worker.shutdown();}
}
