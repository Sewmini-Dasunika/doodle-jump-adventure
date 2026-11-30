package com.adventureplatformer.view;
import com.adventureplatformer.engine.ClassicGame;
import com.adventureplatformer.model.*;
import javax.swing.JPanel;
import java.awt.*;

/** Read-only Java2D renderer for the classic prototype. */
public final class GamePanel extends JPanel {
    private static final Font TITLE=new Font(Font.SANS_SERIF,Font.BOLD,28);
    private static final Font LABEL=new Font(Font.SANS_SERIF,Font.BOLD,18);
    private static final Font SMALL=new Font(Font.SANS_SERIF,Font.PLAIN,14);
    private final SimulationState state;
    private final ClassicGame game;
    public GamePanel(SimulationState state,ClassicGame game){
        this.state=state;this.game=game;setPreferredSize(new Dimension(GameConfig.VIEWPORT_WIDTH,GameConfig.VIEWPORT_HEIGHT));setDoubleBuffered(true);
    }
    @Override protected void paintComponent(Graphics graphics){
        super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();
        try{
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            g.setPaint(new GradientPaint(0,0,new Color(19,32,55),0,h,new Color(42,75,97)));g.fillRect(0,0,w,h);
            g.setColor(new Color(255,255,255,22));
            int offset=Math.floorMod((int)Math.floor(-game.camera().top()),40);
            for(int y=offset;y<h;y+=40)g.drawLine(0,y,w,y);
            for(int x=0;x<w;x+=40)g.drawLine(x,0,x,h);
            for(Platform p:game.platforms()){
                int x=(int)Math.round(p.x()),y=(int)Math.round(game.camera().screenY(p.y()));
                g.setColor(new Color(35,125,105));g.fillRoundRect(x,y,p.width(),p.height(),8,8);
                g.setColor(new Color(116,227,174));g.fillRoundRect(x,y,p.width(),5,6,6);
            }
            Player p=game.player();int x=(int)Math.round(p.x()),y=(int)Math.round(game.camera().screenY(p.y()));
            g.setColor(new Color(255,193,85));g.fillRoundRect(x,y,p.width(),p.height(),12,12);
            g.setColor(new Color(35,42,55));g.fillOval(x+7,y+10,5,7);g.fillOval(x+20,y+10,5,7);g.drawArc(x+10,y+17,12,10,180,180);
            g.setColor(new Color(12,20,35,220));g.fillRoundRect(12,12,w-24,62,14,14);
            g.setFont(LABEL);g.setColor(Color.WHITE);g.drawString("CLASSIC  /  SCORE  "+game.score(),25,37);
            g.setFont(SMALL);g.drawString("A / D or arrows     Esc: pause",25,59);
            if(state.getMode()==GameModeState.PAUSED||game.gameOver()){
                g.setColor(new Color(0,0,0,170));g.fillRect(0,0,w,h);
                g.setColor(Color.WHITE);g.setFont(TITLE);center(g,game.gameOver()?"GAME OVER":"PAUSED",h/2-25,w);
                g.setFont(LABEL);center(g,game.gameOver()?"Score: "+game.score():"Press Esc to resume",h/2+10,w);
                if(game.gameOver()){g.setFont(SMALL);center(g,"Press Enter to restart",h/2+40,w);}
            }
        }finally{g.dispose();}
    }
    private static void center(Graphics2D g,String text,int y,int w){g.drawString(text,(w-g.getFontMetrics().stringWidth(text))/2,y);}
}
