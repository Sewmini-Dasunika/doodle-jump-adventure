package com.adventureplatformer.engine;

import com.adventureplatformer.model.*;
import com.adventureplatformer.analytics.*;
import com.adventureplatformer.custom.CustomLevel;
import java.util.ArrayList;
import java.util.List;

/** Owns gameplay state, independent of Swing and wall-clock time. */
public final class ClassicGame {
    private final List<Platform> platforms = new ArrayList<>();
    private final Camera camera = new Camera();
    private final AbilitySystem abilities = new AbilitySystem();
    private final long seed;
    private CustomLevel custom;
    public CustomLevel customLevel(){return custom;}
    public void startCustom(CustomLevel level){level.requireValid();finishAttempt();custom=level;world=level.theme();difficulty.reset();restart();}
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
    private final CampaignProgress progress;
    private final java.util.function.IntConsumer saveProgress;
    private final DifficultyManager difficulty = new DifficultyManager();
    private final List<Gem> gems = new ArrayList<>();
    private double bestLandingY;
    private int collected;
    private boolean completed;
    private boolean rewindEpisode;
    private Attempt attempt;
    private java.util.function.Consumer<Session> sessionSink = s -> {};
    public void setSessionSink(java.util.function.Consumer<Session> sink){sessionSink=java.util.Objects.requireNonNull(sink);}
    public void finishAttempt(){
        if(attempt!=null){if(custom==null)sessionSink.accept(attempt.finish(world,completed?"COMPLETE":gameOver?"FAILED":"ABANDONED",score,collected));attempt=null;}
    }
    private void struggle(){var old=difficulty.level();difficulty.struggle();if(attempt!=null&&old!=difficulty.level())attempt.difficultyChanged();}
    private void success(){var old=difficulty.level();difficulty.success();if(attempt!=null&&old!=difficulty.level())attempt.difficultyChanged();}

    public ClassicGame(long seed) { this(seed,new CampaignProgress(0),n -> {}); }
    public ClassicGame(long seed,CampaignProgress progress,java.util.function.IntConsumer saveProgress) {
        this.seed=seed;this.progress=progress;this.saveProgress=saveProgress;restart();
    }
    public void restart() {
        finishAttempt();
        if(custom!=null){restartCustom();return;}
        generator = new PlatformGenerator(seed,world);
        environment = new EnvironmentSystem(world); dynamic.clear(); generated=0; menu=false;
        gems.clear();collected=0;completed=false;rewindEpisode=false;
        camera.reset(); abilities.reset(); platforms.clear(); score = 0; gameOver = false;
        highest = new Platform((GameConfig.VIEWPORT_WIDTH - GameConfig.PLATFORM_WIDTH) / 2.0,
                GameConfig.VIEWPORT_HEIGHT - 55);
        platforms.add(highest);bestLandingY=highest.y();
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
    private void restartCustom(){
        menu=false;completed=false;gameOver=false;rewindEpisode=false;collected=0;score=0;generated=0;
        abilities.reset();platforms.clear();dynamic.clear();gems.clear();camera.reset();difficulty.reset();
        environment=new EnvironmentSystem(World.CLASSIC); // custom theme is visual only
        for(var item:custom.items())switch(item.kind()){
            case STATIC -> platforms.add(item.asPlatform());
            case MOVING -> dynamic.add(new DynamicPlatform(item.asPlatform(),DynamicPlatform.Kind.MOVING,0));
            case FADING -> dynamic.add(new DynamicPlatform(item.asPlatform(),DynamicPlatform.Kind.DISAPPEARING,0));
            case GEM -> gems.add(new Gem(item.x(),item.y()));
            default -> {}
        }
        var spawn=custom.marker(CustomLevel.Kind.SPAWN);
        player=new Player(spawn.x()-GameConfig.PLAYER_WIDTH/2.0,spawn.y()-GameConfig.PLAYER_HEIGHT);
        player.setVelocity(0,GameConfig.BOUNCE_VELOCITY);startY=player.y();bestLandingY=spawn.y();
        camera.restore(spawn.y()-650);highest=null;cloneSwitch=null;gatedPlatform=null;
    }
    private void fill() {
        while (highest.y() > camera.top() - 120) {
            highest = generator.next(highest,world==World.CLASSIC?DifficultyManager.Level.NORMAL:difficulty.level()); platforms.add(highest);
            generated++;
            if(world!=World.CLASSIC && generated%2==0)gems.add(new Gem(highest.x()+highest.width()/2.0-7,highest.y()-30));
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
        if (menu || completed) return;
        if (!Double.isFinite(dt) || dt <= 0) throw new IllegalArgumentException("Invalid timestep");
        if (!rewindHeld) {abilities.releaseRewind();rewindEpisode=false;}
        if (rewindHeld) {
            PlayerSnapshot frame = abilities.rewind(player);
            if (frame != null) {
                if(attempt==null)attempt=new Attempt();
                attempt.tick(dt);
                if(!rewindEpisode){attempt.rewind();struggle();rewindEpisode=true;}
                camera.restore(frame.cameraTop());
                gameOver = false;
                return;
            }
        }
        if (gameOver) return;
        if(attempt==null)attempt=new Attempt();
        attempt.tick(dt);
        abilities.record(player, camera.top());
        abilities.beginForward(rewindHeld);
        boolean summoned = false;
        if (!rewindHeld) {
            if (gravityRequest && abilities.toggleGravity()) attempt.gravity();
            if (cloneRequest) {summoned = abilities.summonClone();if(summoned)attempt.cloneUsed();}
        }
        // The ghost position used for collision is the same position rendered after this step.
        // A newly summoned ghost begins at frame zero; subsequent steps advance once.
        if (!summoned) abilities.advanceClone();
        environment.advance(dt);
        GravityDirection stepGravity=abilities.gravity();
        Platform hit=PhysicsEngine.stepWithContact(player,direction,dt,platformsForCollision(),stepGravity,environment.wind());
        if(hit!=null)attempt.landing();
        if(hit!=null)for(DynamicPlatform d:dynamic){if(hit.equals(d.at(environment.time())))d.contact(environment.time());}
        if(hit!=null && abilities.gravity()==GravityDirection.DOWN && hit.y()<bestLandingY-1 && platforms.contains(hit)){
            bestLandingY=hit.y();success();
        }
        abilities.finishForward();
        camera.follow(player.y());
        score = Math.max(score, (int)Math.max(0, startY - player.y()));
        if (environment.hits(player,camera) || (custom!=null && custom.hitsHazard(player)) || camera.screenY(player.y()) > GameConfig.VIEWPORT_HEIGHT) { gameOver = true; attempt.fall(); struggle(); return; }
        int before=gems.size();gems.removeIf(g -> g.overlaps(player));collected+=before-gems.size();
        if(custom!=null){
            if(hit!=null && hit.equals(custom.markerPlatform(CustomLevel.Kind.GOAL)) && stepGravity==GravityDirection.DOWN){completed=true;finishAttempt();}
            return; // finite user layout, no generation or pruning
        }
        if(mission().achieved(score,collected)){
            completed=true;if(progress.complete(world))saveProgress.accept(progress.completed());finishAttempt();return;
        }
        fill();
        // Keep older platforms reachable from the oldest retained snapshot.
        double keepBelow = abilities.oldestCameraTop(camera.top()) + GameConfig.VIEWPORT_HEIGHT + 100;
        platforms.removeIf(p -> p.y() > keepBelow);
        dynamic.removeIf(p -> p.y() > keepBelow);
        gems.removeIf(g -> g.y()>keepBelow);
    }
    private List<Platform> platformsForCollision() {
        List<Platform> active = new ArrayList<>(platforms);
        for(DynamicPlatform d:dynamic){Platform p=d.at(environment.time());if(p!=null)active.add(p);}
        if(cloneSwitchActive())active.add(gatedPlatform);
        return active;
    }
    public void selectWorld(World selected){finishAttempt();if(custom!=null||world!=selected)difficulty.reset();custom=null;world=java.util.Objects.requireNonNull(selected);restart();}
    public boolean trySelectWorld(World selected){if(!progress.unlocked(selected))return false;selectWorld(selected);return true;}
    public Mission mission(){return Mission.forWorld(world);}
    public CampaignProgress progress(){return progress;}
    public DifficultyManager.Level difficulty(){return difficulty.level();}
    public List<Gem> gems(){return List.copyOf(gems);}
    public int collected(){return collected;}
    public boolean completed(){return completed;}
    public void openMenu(){finishAttempt();menu=true;}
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
    public boolean cloneSwitchActive() { return cloneSwitch!=null && cloneSwitch.overlaps(abilities.ghost()); }
}
