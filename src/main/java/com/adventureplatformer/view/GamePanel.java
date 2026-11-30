package com.adventureplatformer.view;

import com.adventureplatformer.engine.AbilitySystem;
import com.adventureplatformer.engine.ClassicGame;
import com.adventureplatformer.engine.DynamicPlatform;
import com.adventureplatformer.engine.EnvironmentSystem;
import com.adventureplatformer.model.*;
import javax.swing.JPanel;
import java.awt.*;

/** Read-only Java2D renderer for the abilities prototype. */
public final class GamePanel extends JPanel {
    private static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 28);
    private static final Font LABEL = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    private static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Color GOLD = new Color(255,193,85), PURPLE = new Color(192,132,252), BLUE = new Color(96,165,250);
    private final SimulationState state;
    private final ClassicGame game;
    public GamePanel(SimulationState state, ClassicGame game) {
        this.state = state; this.game = game;
        setPreferredSize(new Dimension(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT));
        setDoubleBuffered(true);
    }
    private int screen(double y) { return (int)Math.round(game.camera().screenY(y)); }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D)graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if(game.menu()){drawMenu(g,w,h);return;}
            AbilitySystem a = game.abilities();
            EnvironmentSystem env=game.environment();
            Color[] theme=theme(game.world());
            boolean inverted = a.gravity() == GravityDirection.UP;
            g.setPaint(new GradientPaint(0,0,inverted ? new Color(46,25,72) : theme[0],
                    0, h, theme[1]));
            g.fillRect(0,0,w,h);
            g.setColor(new Color(255,255,255,22));
            int offset = Math.floorMod((int)Math.floor(-game.camera().top()),40);
            for (int y=offset;y<h;y+=40) g.drawLine(0,y,w,y);
            for (int x=0;x<w;x+=40) g.drawLine(x,0,x,h);
            for (Platform p : game.platforms()) drawPlatform(g,p,inverted);
            for(Gem gem:game.gems()){
                int x=(int)gem.x(),y=screen(gem.y());g.setColor(GOLD);
                g.fillPolygon(new int[]{x+7,x+14,x+7,x},new int[]{y,y+7,y+14,y+7},4);
            }
            for(DynamicPlatform d:game.dynamicPlatforms()){
                Platform p=d.at(env.time()); if(p==null)continue;
                g.setColor(d.kind()==DynamicPlatform.Kind.MOVING?BLUE:PURPLE);
                g.fillRoundRect((int)p.x(),screen(p.y()),p.width(),p.height(),8,8);
                g.setColor(Color.WHITE);g.setFont(SMALL);
                g.drawString(d.kind()==DynamicPlatform.Kind.MOVING?"MOVING":"FADES",(int)p.x()+4,screen(p.y())-4);
            }
            if(Double.isFinite(env.lavaY())){
                int ly=screen(env.lavaY());if(ly<h){g.setColor(new Color(190,50,20));g.fillRect(0,Math.max(0,ly),w,h-Math.max(0,ly));g.setColor(new Color(255,170,55));g.drawLine(0,ly,w,ly);}
            }
            if(env.rockEnabled()){
                int rx=(int)env.rockX(),ry=(int)env.rockScreenY();
                if(env.rockWarning()){g.setColor(new Color(255,160,80,90));g.fillRect(rx,0,22,h);}
                else {g.setColor(new Color(240,135,80));g.fillOval(rx,ry,22,22);}
            }
            if(game.customLevel()!=null){
                for(var item:game.customLevel().items()){
                    if(item.kind()==com.adventureplatformer.custom.CustomLevel.Kind.HAZARD){g.setColor(new Color(240,90,70));g.fillRect(item.x(),screen(item.y()),item.width(),24);g.setColor(Color.WHITE);g.drawString("HAZARD",item.x(),screen(item.y())-4);}
                    if(item.kind()==com.adventureplatformer.custom.CustomLevel.Kind.GOAL){g.setColor(GOLD);g.drawLine(item.x(),screen(item.y()),item.x(),screen(item.y())-36);g.fillPolygon(new int[]{item.x(),item.x()+25,item.x()},new int[]{screen(item.y())-36,screen(item.y())-27,screen(item.y())-18},3);}
                }
            } else {
            CloneSwitch trigger = game.cloneSwitch();
            int tx = (int)trigger.x(), ty = screen(trigger.y());
            g.setColor(game.cloneSwitchActive() ? new Color(192,132,252,100) : new Color(192,132,252,35));
            g.fillRoundRect(tx,ty,trigger.width(),trigger.height(),8,8);
            g.setColor(PURPLE);g.drawRoundRect(tx,ty,trigger.width(),trigger.height(),8,8);
            g.setFont(SMALL);g.drawString("CLONE",tx+8,ty+14);
            Platform gate = game.gatedPlatform();
            int gx=(int)gate.x(),gy=screen(gate.y());
            g.setColor(PURPLE);
            if (game.cloneSwitchActive()) g.fillRoundRect(gx,gy,gate.width(),gate.height(),8,8);
            else g.drawRoundRect(gx,gy,gate.width(),gate.height(),8,8);
            g.drawString(game.cloneSwitchActive()?"UNLOCKED":"LOCKED",gx,gy-5);
            }
            if (a.rewinding()) {
                for (PlayerSnapshot snapshot : a.trail()) {
                    g.setColor(new Color(96,165,250,40));
                    g.fillRoundRect((int)snapshot.x(),screen(snapshot.y()),GameConfig.PLAYER_WIDTH,GameConfig.PLAYER_HEIGHT,12,12);
                }
            }
            PlayerSnapshot ghost = a.ghost();
            if (ghost != null) drawPlayer(g,(int)ghost.x(),screen(ghost.y()),new Color(192,132,252,135),ghost.gravity()==GravityDirection.UP);
            Player p = game.player();
            drawPlayer(g,(int)Math.round(p.x()),screen(p.y()),a.rewinding()?BLUE:GOLD,inverted);
            if(env.storm()) {g.setColor(new Color(12,14,34,100));g.fillRect(0,0,w,h);}
            // Compact HUD retains visibility of the playfield.
            g.setColor(new Color(12,20,35,235));g.fillRoundRect(12,12,w-24,game.customLevel()!=null?135:game.world()==World.CLASSIC?108:135,14,14);
            g.setFont(LABEL);g.setColor(Color.WHITE);g.drawString((game.customLevel()!=null?"CUSTOM":game.world().title().toUpperCase(java.util.Locale.ROOT))+" / "+game.score(),25,35);
            g.setFont(SMALL);g.drawString("A/D: move   Esc: pause   M: worlds",25,55);
            int col=(w-56)/3;
            meter(g,25,67,col-8,"G: "+(inverted?"UP":"DOWN"),a.gravityFraction(),PURPLE);
            meter(g,25+col,67,col-8,"R: rewind",a.availableRewindFraction(),BLUE);
            String clone=a.cloneRemainingTicks()>0?"C: ghost":a.cloneCooldownTicks()>0?"C: cooldown":a.historySize()<15?"C: recording":"C: ready";
            meter(g,25+2*col,67,col-8,clone,a.cloneRemainingTicks()>0?a.cloneRemainingTicks()/(double)AbilitySystem.HISTORY_TICKS:
                    1-a.cloneCooldownTicks()/(double)AbilitySystem.CLONE_COOLDOWN_TICKS,PURPLE);
            g.setColor(Color.WHITE);g.drawString(a.rewinding()?"REWINDING — release R to resume":(env.storm()?"STORM — reduced visibility":game.world()==World.LAVA?"Lava rising after 5s — keep climbing":String.format(java.util.Locale.ROOT,"Wind: %+.0f px/s | Hold R to rewind",env.wind())),25,110);
            if(game.customLevel()!=null){g.setColor(GOLD);g.drawString("Land on the goal flag | Gems: "+game.collected(),25,133);}
            else if(game.world()!=World.CLASSIC){g.setColor(GOLD);g.drawString("Goal: "+game.mission().score()+" | Gems: "+game.collected()+"/"+game.mission().gems()+" | "+game.difficulty(),25,133);}
            if(game.completed()){
                g.setColor(new Color(0,0,0,190));g.fillRect(0,0,w,h);g.setColor(GOLD);g.setFont(TITLE);
                center(g,game.customLevel()!=null?"CUSTOM LEVEL COMPLETE":game.progress().finished()?"ADVENTURE COMPLETE":"WORLD COMPLETE",h/2-25,w);
                g.setColor(Color.WHITE);g.setFont(LABEL);center(g,"Score: "+game.score()+"   Gems: "+game.collected(),h/2+10,w);
                g.setFont(SMALL);center(g,"Press M to return to the world menu",h/2+45,w);
            } else if (state.getMode()==GameModeState.PAUSED || game.gameOver()) {
                g.setColor(new Color(0,0,0,170));g.fillRect(0,0,w,h);
                g.setColor(Color.WHITE);g.setFont(TITLE);center(g,game.gameOver()?"GAME OVER":"PAUSED",h/2-25,w);
                g.setFont(LABEL);center(g,game.gameOver()?"Score: "+game.score():"Press Esc to resume",h/2+10,w);
                if (game.gameOver()) {g.setFont(SMALL);center(g,game.abilities().canRewind()?"Hold R to recover or Enter to restart":"Press Enter to restart",h/2+40,w);}
            }
        } finally { g.dispose(); }
    }
    private static Color[] theme(World world){
        return switch(world){
            case CLASSIC -> new Color[]{new Color(19,32,55),new Color(42,75,97)};
            case SKY -> new Color[]{new Color(24,76,124),new Color(91,151,180)};
            case FOREST -> new Color[]{new Color(16,49,39),new Color(48,94,62)};
            case LAVA -> new Color[]{new Color(64,21,27),new Color(112,51,25)};
            case COSMIC -> new Color[]{new Color(23,17,58),new Color(66,38,91)};
        };
    }
    private void drawMenu(Graphics2D g,int w,int h){
        g.setPaint(new GradientPaint(0,0,new Color(12,20,35),0,h,new Color(35,49,75)));g.fillRect(0,0,w,h);
        g.setColor(Color.WHITE);g.setFont(TITLE);center(g,"DOODLE JUMP",55,w);
        g.setFont(LABEL);center(g,"Choose a world",85,w);
        String[] notes={"Endless baseline + abilities","Wind and moving platforms","Wind and fading platforms","Rising lava and falling rocks","Storms, rocks and mixed platforms"};
        World[] worlds=World.values();
        for(int i=0;i<worlds.length;i++){
            int y=115+i*105; Color[] colors=theme(worlds[i]);g.setColor(game.progress().unlocked(worlds[i])?colors[1]:new Color(52,61,77));g.fillRoundRect(24,y,w-48,88,14,14);
            g.setColor(Color.WHITE);g.setFont(LABEL);g.drawString(i+"  "+worlds[i].title()+(game.progress().unlocked(worlds[i])?"":"  [LOCKED]"),42,y+32);
            g.setFont(SMALL);g.drawString(i==0?notes[i]:"Goal: "+Mission.forWorld(worlds[i]).score()+" | Gems: "+Mission.forWorld(worlds[i]).gems()+(i<=game.progress().completed()?" | Complete":""),42,y+57);
        }
        g.setColor(Color.WHITE);g.setFont(SMALL);center(g,"E: Custom Level Editor / Play custom levels",h-65,w);center(g,"0–4: start | M: menu | T: analytics",h-40,w);
    }
    private void drawPlatform(Graphics2D g, Platform p, boolean inverted) {
        int x=(int)Math.round(p.x()),y=screen(p.y());
        g.setColor(new Color(35,125,105));g.fillRoundRect(x,y,p.width(),p.height(),8,8);
        g.setColor(new Color(116,227,174));g.fillRoundRect(x,inverted?y+p.height()-5:y,p.width(),5,6,6);
    }
    private static void drawPlayer(Graphics2D g,int x,int y,Color color,boolean inverted) {
        g.setColor(color);g.fillRoundRect(x,y,GameConfig.PLAYER_WIDTH,GameConfig.PLAYER_HEIGHT,12,12);
        g.setColor(new Color(35,42,55,color.getAlpha()));
        int eyeY=inverted?y+23:y+10;
        g.fillOval(x+7,eyeY,5,7);g.fillOval(x+20,eyeY,5,7);
        g.drawArc(x+10,inverted?y+12:y+17,12,10,inverted?0:180,180);
    }
    private static void meter(Graphics2D g,int x,int y,int w,String title,double fraction,Color color) {
        g.setColor(Color.WHITE);g.setFont(SMALL);g.drawString(title,x,y+10);
        g.setColor(new Color(64,78,99));g.fillRoundRect(x,y+16,w,7,7,7);
        g.setColor(color);g.fillRoundRect(x,y+16,(int)Math.round(w*Math.max(0,Math.min(1,fraction))),7,7,7);
    }
    private static void center(Graphics2D g,String text,int y,int w){g.drawString(text,(w-g.getFontMetrics().stringWidth(text))/2,y);}
}
