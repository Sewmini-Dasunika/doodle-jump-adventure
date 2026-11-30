package com.adventureplatformer.view;

import com.adventureplatformer.engine.AbilitySystem;
import com.adventureplatformer.engine.ClassicGame;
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
            AbilitySystem a = game.abilities();
            boolean inverted = a.gravity() == GravityDirection.UP;
            g.setPaint(new GradientPaint(0,0,inverted ? new Color(46,25,72) : new Color(19,32,55),
                    0, h, new Color(42,75,97)));
            g.fillRect(0,0,w,h);
            g.setColor(new Color(255,255,255,22));
            int offset = Math.floorMod((int)Math.floor(-game.camera().top()),40);
            for (int y=offset;y<h;y+=40) g.drawLine(0,y,w,y);
            for (int x=0;x<w;x+=40) g.drawLine(x,0,x,h);
            for (Platform p : game.platforms()) drawPlatform(g,p,inverted);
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
            // Compact HUD retains visibility of the playfield.
            g.setColor(new Color(12,20,35,235));g.fillRoundRect(12,12,w-24,108,14,14);
            g.setFont(LABEL);g.setColor(Color.WHITE);g.drawString("ABILITIES  /  SCORE  "+game.score(),25,35);
            g.setFont(SMALL);g.drawString("A/D or arrows: move   Esc: pause",25,55);
            int col=(w-56)/3;
            meter(g,25,67,col-8,"G: "+(inverted?"UP":"DOWN"),a.gravityFraction(),PURPLE);
            meter(g,25+col,67,col-8,"R: rewind",a.availableRewindFraction(),BLUE);
            String clone=a.cloneRemainingTicks()>0?"C: ghost":a.cloneCooldownTicks()>0?"C: cooldown":a.historySize()<15?"C: recording":"C: ready";
            meter(g,25+2*col,67,col-8,clone,a.cloneRemainingTicks()>0?a.cloneRemainingTicks()/(double)AbilitySystem.HISTORY_TICKS:
                    1-a.cloneCooldownTicks()/(double)AbilitySystem.CLONE_COOLDOWN_TICKS,PURPLE);
            g.setColor(Color.WHITE);g.drawString(a.rewinding()?"REWINDING — release R to resume":"Hold R to rewind; G and C are single presses",25,110);
            if (state.getMode()==GameModeState.PAUSED || game.gameOver()) {
                g.setColor(new Color(0,0,0,170));g.fillRect(0,0,w,h);
                g.setColor(Color.WHITE);g.setFont(TITLE);center(g,game.gameOver()?"GAME OVER":"PAUSED",h/2-25,w);
                g.setFont(LABEL);center(g,game.gameOver()?"Score: "+game.score():"Press Esc to resume",h/2+10,w);
                if (game.gameOver()) {g.setFont(SMALL);center(g,game.abilities().canRewind()?"Hold R to recover or Enter to restart":"Press Enter to restart",h/2+40,w);}
            }
        } finally { g.dispose(); }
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
