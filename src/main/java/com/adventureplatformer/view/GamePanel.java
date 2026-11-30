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
    private static final Font TITLE = UiTheme.display(32);
    private static final Font LABEL = UiTheme.font(Font.BOLD, 18);
    private static final Font SMALL = UiTheme.font(Font.PLAIN, 13);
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
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            int w = getWidth(), h = getHeight();
            if(game.menu()){drawMenu(g,w,h);return;}
            AbilitySystem a = game.abilities();
            EnvironmentSystem env=game.environment();
            boolean inverted = a.gravity() == GravityDirection.UP;
            double time=state.getElapsedSimSeconds();
            GameArt.background(g,game.world(),w,h,game.camera().top(),time,inverted);
            for (Platform p : game.platforms()) drawPlatform(g,p,inverted);
            for(Gem gem:game.gems()){
                GameArt.gem(g,(int)gem.x(),screen(gem.y()),time);
            }
            for(DynamicPlatform d:game.dynamicPlatforms()){
                Platform p=d.at(env.time()); if(p==null)continue;
                g.setColor(d.kind()==DynamicPlatform.Kind.MOVING?BLUE:PURPLE);
                GameArt.platform(g,(int)p.x(),screen(p.y()),p.width(),p.height(),d.kind()==DynamicPlatform.Kind.MOVING?BLUE:PURPLE,inverted);
                plaque(g,(int)p.x()+p.width()/2,screen(p.y())-6,d.kind()==DynamicPlatform.Kind.MOVING?"Glider":"Vanishing",d.kind()==DynamicPlatform.Kind.MOVING?BLUE:PURPLE);
            }
            if(Double.isFinite(env.lavaY())){
                int ly=screen(env.lavaY());if(ly<h){g.setPaint(new GradientPaint(0,Math.max(0,ly),new Color(255,125,30),0,Math.max(0,ly)+100,new Color(158,31,29)));g.fillRect(0,Math.max(0,ly),w,h-Math.max(0,ly));g.setColor(new Color(255,203,84));g.drawLine(0,ly,w,ly);}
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
            boolean active=game.cloneSwitchActive();
            Color magic=active?new Color(110,245,185):PURPLE;
            g.setColor(new Color(magic.getRed(),magic.getGreen(),magic.getBlue(),35));
            g.fillRoundRect(tx,ty,trigger.width(),trigger.height(),18,18);
            int cx=tx+trigger.width()/2,cy=ty+trigger.height()/2;
            g.setStroke(new BasicStroke(2));g.setColor(magic);
            g.drawOval(cx-22,cy-25,44,50);g.drawOval(cx-16,cy-19,32,38);
            for(int i=0;i<4;i++){double angle=time*1.8+i*Math.PI/2;int px=cx+(int)(22*Math.cos(angle)),py=cy+(int)(25*Math.sin(angle));g.fillOval(px-3,py-3,6,6);}
            GameArt.mascot(g,cx-16,cy-20,new Color(192,132,252,150),false,0,time);
            plaque(g,cx,ty-9,"Echo pad",magic);
            Platform gate=game.gatedPlatform();int gx=(int)gate.x(),gy=screen(gate.y());
            if(active)GameArt.platform(g,gx,gy,gate.width(),gate.height(),magic,inverted);
            else {g.setColor(new Color(192,132,252,45));g.fillRoundRect(gx,gy,gate.width(),gate.height(),8,8);g.setColor(PURPLE);g.drawRoundRect(gx,gy,gate.width(),gate.height(),8,8);for(int i=8;i<gate.width()-5;i+=15)g.drawLine(gx+i,gy+3,gx+i-5,gy+gate.height()-3);}
            plaque(g,gx+gate.width()/2,gy-8,active?"Unsealed":"Sealed",magic);
            g.setStroke(new BasicStroke(1));
            }
            if (a.rewinding()) {
                for (PlayerSnapshot snapshot : a.trail()) {
                    g.setColor(new Color(96,165,250,40));
                    g.fillRoundRect((int)snapshot.x(),screen(snapshot.y()),GameConfig.PLAYER_WIDTH,GameConfig.PLAYER_HEIGHT,12,12);
                }
            }
            PlayerSnapshot ghost = a.ghost();
            if (ghost != null) GameArt.mascot(g,(int)ghost.x(),screen(ghost.y()),new Color(192,132,252,135),ghost.gravity()==GravityDirection.UP,0,time);
            Player p = game.player();
            GameArt.mascot(g,(int)Math.round(p.x()),screen(p.y()),a.rewinding()?BLUE:GOLD,inverted,p.vy(),time);
            if(env.storm()) {g.setColor(new Color(12,14,34,100));g.fillRect(0,0,w,h);}
            drawHud(g,w,a,env,inverted);
            if(game.completed() || state.getMode()==GameModeState.PAUSED || game.gameOver()) drawOverlay(g,w,h);
        } finally { g.dispose(); }
    }
    private static final Font HERO=UiTheme.display(39), CARD=UiTheme.display(21), MICRO=UiTheme.font(Font.BOLD,11), SCORE=UiTheme.display(32);
    private static final Color MUTED=new Color(209,220,239), INK=new Color(23,24,48);
    private static Color tint(Color c,int a){return new Color(c.getRed(),c.getGreen(),c.getBlue(),a);}
    private static void candy(Graphics2D g,int x,int y,int w,int h,Color c){
        g.setColor(new Color(8,8,25,150));g.fillRoundRect(x,y+4,w,h,20,20);
        g.setColor(c.darker().darker());g.fillRoundRect(x,y,w,h,20,20);
        g.setPaint(new GradientPaint(x,y,c.brighter(),x,y+h,c.darker()));g.fillRoundRect(x+1,y+1,w-2,h-5,19,19);
        g.setColor(tint(Color.WHITE,80));g.drawRoundRect(x+2,y+2,w-5,h-8,17,17);
    }
    private static void outlined(Graphics2D g,String text,Font font,int x,int y,Color c){
        g.setFont(font);g.setColor(new Color(16,15,35));g.drawString(text,x+1,y+2);g.setColor(c);g.drawString(text,x,y);
    }
    private static void centered(Graphics2D g,String text,Font font,int y,int w,Color c){g.setFont(font);outlined(g,text,font,(w-g.getFontMetrics().stringWidth(text))/2,y,c);}
    private static void plaque(Graphics2D g,int cx,int y,String text,Color c){g.setFont(MICRO);int w=g.getFontMetrics().stringWidth(text)+16;g.setColor(new Color(20,16,42,220));g.fillRoundRect(cx-w/2,y-16,w,19,12,12);g.setColor(c);g.drawString(text,cx-w/2+8,y-3);}
    private void drawOverlay(Graphics2D g,int w,int h){
        boolean complete=game.completed(),ended=game.gameOver()&&!complete;Color accent=complete?GOLD:GameArt.accent(game.world());
        g.setColor(new Color(7,9,26,175));g.fillRect(0,0,w,h);
        int x=24,y=h/2-145,bw=w-48;
        g.setColor(new Color(6,7,24,180));g.fillRoundRect(x,y+7,bw,290,36,36);
        g.setPaint(new GradientPaint(x,y,new Color(59,48,91),x,y+290,new Color(25,26,55)));g.fillRoundRect(x,y,bw,290,36,36);
        g.setColor(accent);g.setStroke(new BasicStroke(3));g.drawRoundRect(x+2,y+2,bw-4,286,34,34);g.setStroke(new BasicStroke(1));
        String title=complete?(game.customLevel()!=null?"Level cleared!":game.progress().finished()?"Adventure cleared!":"World cleared!"):ended?"Game over!":"Paused";
        centered(g,title,UiTheme.fitted(g,HERO,title,bw-30),y+61,w,Color.WHITE);
        centered(g,complete||ended?"Your score":"Score so far",LABEL,y+99,w,MUTED);
        String score=Integer.toString(game.score());centered(g,score,UiTheme.fitted(g,UiTheme.display(54),score,bw-28),y+155,w,GOLD);
        if(complete){centered(g,"Gems collected: "+game.collected(),LABEL,y+184,w,GOLD);keyHint(g,x+48,y+205,bw-96,"M   World map",accent);}
        else if(ended&&game.abilities().canRewind()){keyHint(g,x+15,y+205,(bw-40)/2,"Hold R · Rewind",BLUE);keyHint(g,x+25+(bw-40)/2,y+205,(bw-40)/2,"Enter · Retry",accent);}
        else keyHint(g,x+48,y+205,bw-96,ended?"Enter · Try again":"Esc · Keep jumping",accent);
        if(!complete)centered(g,"M  World map",SMALL,y+268,w,MUTED);
    }
    private static void keyHint(Graphics2D g,int x,int y,int w,String label,Color accent){candy(g,x,y,w,38,accent.darker());Font f=UiTheme.fitted(g,LABEL,label,w-14);g.setFont(f);outlined(g,label,f,x+(w-g.getFontMetrics().stringWidth(label))/2,y+24,Color.WHITE);}
    private void drawMenu(Graphics2D g,int w,int h){
        GameArt.background(g,World.COSMIC,w,h,0,0,false);
        centered(g,"Doodle Jump",UiTheme.fitted(g,HERO,"Doodle Jump",w-40),48,w,GOLD);
        centered(g,"ADVENTURE",UiTheme.display(24),78,w,Color.WHITE);
        centered(g,"Pick a world and jump in!",SMALL,101,w,MUTED);
        String[] notes={"How high can you go?","Ride the winds","Leap through the woods","Escape the rising lava","Jump among the stars"};
        World[] worlds=World.values();
        for(int i=0;i<worlds.length;i++){
            int y=115+i*105;boolean unlocked=game.progress().unlocked(worlds[i]);boolean done=i>0&&i<=game.progress().completed();Color c=unlocked?GameArt.accent(worlds[i]):new Color(113,117,145);
            candy(g,24,y,w-48,88,c.darker());
            g.setColor(new Color(15,19,43,150));g.fillOval(36,y+17,49,49);g.setColor(c);g.drawOval(36,y+17,49,49);
            worldIcon(g,worlds[i],60,y+41,c);g.setFont(MICRO);g.setColor(Color.WHITE);g.drawString(""+i,40,y+75);
            outlined(g,worlds[i].title(),UiTheme.fitted(g,CARD,worlds[i].title(),w-134),96,y+30,Color.WHITE);
            g.setFont(SMALL);g.setColor(Color.WHITE);g.drawString(notes[i],96,y+49);
            if(i>0){g.setFont(MICRO);g.setColor(new Color(255,241,179));g.drawString(Mission.forWorld(worlds[i]).score()+" pts  ·  "+Mission.forWorld(worlds[i]).gems()+" gems",96,y+70);}
            String badge=done?"Cleared!":unlocked?"Go!":"Locked";g.setFont(MICRO);int sw=g.getFontMetrics().stringWidth(badge)+14;g.setColor(new Color(16,19,39,180));g.fillRoundRect(w-34-sw,y+54,sw,20,12,12);g.setColor(Color.WHITE);g.drawString(badge,w-27-sw,y+68);
        }
        int bw=(w-58)/2;keyHint(g,24,h-80,bw,"E  Build a level",new Color(89,184,200));keyHint(g,34+bw,h-80,bw,"T  My stats",new Color(172,126,233));
        centered(g,"0–4  Pick world     ·     F2  Sound",SMALL,h-13,w,MUTED);
    }
    private static void worldIcon(Graphics2D g,World world,int x,int y,Color c){g.setColor(c);switch(world){case CLASSIC->{g.fillRoundRect(x-16,y+7,32,8,6,6);g.fillOval(x-7,y-15,14,19);}case SKY->{g.fillOval(x-18,y-4,36,16);g.fillOval(x-8,y-14,21,22);}case FOREST->{g.fillPolygon(new int[]{x,x-17,x+17},new int[]{y-19,y+10,y+10},3);g.fillRect(x-3,y+8,6,10);}case LAVA->{g.fillPolygon(new int[]{x-18,x-3,x+5,x+18},new int[]{y+13,y-15,y-15,y+13},4);g.setColor(GOLD);g.fillPolygon(new int[]{x-3,x+5,x+2},new int[]{y-15,y-15,y+4},3);}case COSMIC->{g.fillOval(x-12,y-12,24,24);g.setColor(Color.WHITE);g.drawOval(x-20,y-5,40,10);}}}
    private void drawHud(Graphics2D g,int w,AbilitySystem a,EnvironmentSystem env,boolean inverted){
        boolean mission=game.customLevel()!=null||game.world()!=World.CLASSIC;Color accent=GameArt.accent(game.world());
        int hh=mission?132:108;g.setColor(new Color(7,8,26,120));g.fillRoundRect(10,13,w-20,hh,26,26);g.setColor(new Color(23,25,49,235));g.fillRoundRect(10,8,w-20,hh,26,26);g.setColor(tint(accent,170));g.drawRoundRect(10,8,w-21,hh-1,26,26);
        String name=game.customLevel()!=null?"Custom adventure":game.world().title();outlined(g,name,UiTheme.fitted(g,CARD,name,w-175),22,34,accent);
        String score=Integer.toString(game.score());Font sf=UiTheme.fitted(g,SCORE,score,110);g.setFont(sf);outlined(g,score,sf,w-23-g.getFontMetrics().stringWidth(score),36,GOLD);
        int col=(w-42)/3;
        meter(g,20,43,col-5,"G",inverted?"Gravity ↑":"Gravity ↓",a.gravityFraction(),PURPLE);
        meter(g,20+col,43,col-5,"R","Rewind",a.availableRewindFraction(),BLUE);
        String clone=a.cloneRemainingTicks()>0?"Echo active":a.cloneCooldownTicks()>0?"Charging":a.historySize()<15?"Recording":"Echo ready";
        meter(g,20+2*col,43,col-5,"C",clone,a.cloneRemainingTicks()>0?a.cloneRemainingTicks()/(double)AbilitySystem.HISTORY_TICKS:1-a.cloneCooldownTicks()/(double)AbilitySystem.CLONE_COOLDOWN_TICKS,PURPLE);
        String hint=a.rewinding()?"Release R to keep jumping!":env.storm()?"Watch out! Cosmic storm":game.world()==World.LAVA?"Keep climbing! Lava rising":env.wind()!=0?"Wind "+(env.wind()>0?"→":"←"):"Keep jumping!";
        g.setFont(SMALL);g.setColor(MUTED);g.drawString(hint,22,91);
        if(mission){String q=game.customLevel()!=null?"Reach the flag":"Goal "+game.mission().score();String gems=game.customLevel()!=null?"Gems "+game.collected():"Gems "+game.collected()+"/"+game.mission().gems();chip(g,20,98,q,GOLD);chip(g,20+col,98,gems,GOLD);chip(g,20+2*col,98,game.difficulty().toString().toLowerCase(java.util.Locale.ROOT),accent);}
        g.setFont(MICRO);g.setColor(MUTED);g.drawString("A/D Move   ·   Esc Pause   ·   M Map   ·   F2 Sound",22,mission?133:108);
    }
    private static void chip(Graphics2D g,int x,int y,String text,Color c){g.setFont(MICRO);int w=g.getFontMetrics().stringWidth(text)+14;g.setColor(tint(c,40));g.fillRoundRect(x,y,w,20,12,12);g.setColor(c);g.drawString(text,x+7,y+14);}
    private void drawPlatform(Graphics2D g, Platform p, boolean inverted) {
        int x=(int)Math.round(p.x()),y=screen(p.y());
        GameArt.platform(g,x,y,p.width(),p.height(),GameArt.accent(game.world()),inverted);
    }
    private static void meter(Graphics2D g,int x,int y,int w,String key,String title,double fraction,Color color){
        g.setColor(new Color(57,52,87));g.fillRoundRect(x,y,w,35,14,14);g.setColor(color.darker());g.fillRoundRect(x+5,y+4,19,17,7,7);g.setFont(MICRO);g.setColor(Color.WHITE);g.drawString(key,x+11,y+16);g.setFont(UiTheme.fitted(g,MICRO,title,w-33));g.drawString(title,x+28,y+16);
        g.setColor(new Color(16,18,39));g.fillRoundRect(x+6,y+24,w-12,7,7,7);int n=(int)Math.round((w-12)*Math.max(0,Math.min(1,fraction)));if(n>0){g.setColor(color);g.fillRoundRect(x+6,y+24,n,7,7,7);}
    }
}
