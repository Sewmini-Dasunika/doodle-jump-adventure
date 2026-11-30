package com.adventureplatformer.engine;

import com.adventureplatformer.model.*;
import java.util.ArrayList;
import java.util.List;

/** Owns gameplay state, independent of Swing and wall-clock time. */
public final class ClassicGame {
    private final List<Platform> platforms = new ArrayList<>();
    private final Camera camera = new Camera();
    private final AbilitySystem abilities = new AbilitySystem();
    private final long seed;
    private World world = World.CLASSIC;
    private EnvironmentSystem environment;
    private final List<DynamicPlatform> dynamic = new ArrayList<>();
    private int generated;
    private boolean menu;
    private PlatformGenerator generator;
    private Player player;
    private Platform highest;
    private CloneSwitch cloneSwitch;
    private Platform gatedPlatform;
    private double startY;
    private int score;
    private boolean gameOver;

    public ClassicGame(long seed) { this.seed = seed; restart(); }
    public void restart() {
        generator = new PlatformGenerator(seed,world);
        environment = new EnvironmentSystem(world); dynamic.clear(); generated=0; menu=false;
        camera.reset(); abilities.reset(); platforms.clear(); score = 0; gameOver = false;
        highest = new Platform((GameConfig.VIEWPORT_WIDTH - GameConfig.PLATFORM_WIDTH) / 2.0,
                GameConfig.VIEWPORT_HEIGHT - 55);
        platforms.add(highest);
        player = new Player(highest.x() + (highest.width() - GameConfig.PLAYER_WIDTH) / 2.0,
                highest.y() - GameConfig.PLAYER_HEIGHT);
        player.setVelocity(0, GameConfig.BOUNCE_VELOCITY);
        startY = player.y();
        // Optional demonstration: ghost passes through the purple trigger above spawn.
        // Gate is a bonus landing surface; the normal generated route is never blocked.
        cloneSwitch = new CloneSwitch(highest.x() + 15, highest.y() - 65, 60, 55);
        gatedPlatform = new Platform(35, highest.y() - 105, 90, 14, Platform.Surface.TOP_ONLY);
        fill();
    }
    private void fill() {
        while (highest.y() > camera.top() - 120) {
            highest = generator.next(highest); platforms.add(highest);
            generated++;
            if(world!=World.CLASSIC && generated%3==0){
                double x=highest.x()<195?350:25;
                DynamicPlatform.Kind kind=(world==World.FOREST || (world==World.COSMIC && generated%2==0))?DynamicPlatform.Kind.DISAPPEARING:DynamicPlatform.Kind.MOVING;
                dynamic.add(new DynamicPlatform(new Platform(x,highest.y()+25,75,14),kind,generated));
            }
        }
    }
    public void step(int direction, double dt) { step(direction, dt, false, false, false); }
    /** Controls sampled once per simulation step. Rewind takes precedence over other abilities. */
    public void step(int direction, double dt, boolean gravityRequest, boolean rewindHeld, boolean cloneRequest) {
        if (menu) return;
        if (!Double.isFinite(dt) || dt <= 0) throw new IllegalArgumentException("Invalid timestep");
        if (!rewindHeld) abilities.releaseRewind();
        if (rewindHeld) {
            PlayerSnapshot frame = abilities.rewind(player);
            if (frame != null) {
                camera.restore(frame.cameraTop());
                gameOver = false;
                return;
            }
        }
        if (gameOver) return;
        abilities.record(player, camera.top());
        abilities.beginForward(rewindHeld);
        boolean summoned = false;
        if (!rewindHeld) {
            if (gravityRequest) abilities.toggleGravity();
            if (cloneRequest) summoned = abilities.summonClone();
        }
        // The ghost position used for collision is the same position rendered after this step.
        // A newly summoned ghost begins at frame zero; subsequent steps advance once.
        if (!summoned) abilities.advanceClone();
        environment.advance(dt);
        Platform hit=PhysicsEngine.stepWithContact(player,direction,dt,platformsForCollision(),abilities.gravity(),environment.wind());
        if(hit!=null)for(DynamicPlatform d:dynamic){if(hit.equals(d.at(environment.time())))d.contact(environment.time());}
        abilities.finishForward();
        camera.follow(player.y());
        score = Math.max(score, (int)Math.max(0, startY - player.y()));
        if (environment.hits(player,camera) || camera.screenY(player.y()) > GameConfig.VIEWPORT_HEIGHT) { gameOver = true; return; }
        fill();
        // Keep older platforms reachable from the oldest retained snapshot.
        double keepBelow = abilities.oldestCameraTop(camera.top()) + GameConfig.VIEWPORT_HEIGHT + 100;
        platforms.removeIf(p -> p.y() > keepBelow);
        dynamic.removeIf(p -> p.y() > keepBelow);
    }
    private List<Platform> platformsForCollision() {
        List<Platform> active = new ArrayList<>(platforms);
        for(DynamicPlatform d:dynamic){Platform p=d.at(environment.time());if(p!=null)active.add(p);}
        if(cloneSwitchActive())active.add(gatedPlatform);
        return active;
    }
    public void selectWorld(World selected){world=java.util.Objects.requireNonNull(selected);restart();}
    public void openMenu(){menu=true;}
    public boolean menu(){return menu;}
    public World world(){return world;}
    public EnvironmentSystem environment(){return environment;}
    public List<DynamicPlatform> dynamicPlatforms(){return List.copyOf(dynamic);}
    public Player player() { return player; }
    public Camera camera() { return camera; }
    public List<Platform> platforms() { return List.copyOf(platforms); }
    public int score() { return score; }
    public boolean gameOver() { return gameOver; }
    public AbilitySystem abilities() { return abilities; }
    public CloneSwitch cloneSwitch() { return cloneSwitch; }
    public Platform gatedPlatform() { return gatedPlatform; }
    public boolean cloneSwitchActive() { return cloneSwitch.overlaps(abilities.ghost()); }
}
