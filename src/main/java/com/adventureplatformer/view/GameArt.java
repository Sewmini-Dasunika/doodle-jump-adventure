package com.adventureplatformer.view;
import com.adventureplatformer.model.World;
import java.awt.*;
import java.awt.geom.*;

/** Original procedural artwork; all animation derives from simulation time. */
final class GameArt {
    private GameArt() {}
    static Color accent(World w){return switch(w){case CLASSIC->new Color(84,220,194);case SKY->new Color(125,213,255);case FOREST->new Color(143,230,124);case LAVA->new Color(255,153,77);case COSMIC->new Color(192,148,255);};}
    static void background(Graphics2D g,World world,int w,int h,double camera,double time,boolean inverted){
        Color[] c=switch(world){case CLASSIC->new Color[]{new Color(12,25,48),new Color(33,77,91)};case SKY->new Color[]{new Color(32,94,157),new Color(143,211,226)};case FOREST->new Color[]{new Color(12,41,43),new Color(40,92,65)};case LAVA->new Color[]{new Color(42,17,39),new Color(142,59,38)};case COSMIC->new Color[]{new Color(16,12,48),new Color(62,36,108)};};
        g.setPaint(new GradientPaint(0,0,inverted?new Color(52,28,86):c[0],0,h,c[1]));g.fillRect(0,0,w,h);
        g.setColor(new Color(255,255,255,world==World.SKY?40:16));g.fillOval(w-155,55,100,100);g.fillOval(w-170,40,130,130);
        for(int layer=0;layer<2;layer++){
            int shift=Math.floorMod((int)(-camera*(.08+layer*.11)),160);
            for(int i=-1;i<6;i++){
                int x=i*120+layer*48,y=170+Math.floorMod(i*91+shift+layer*100,Math.max(1,h-100));
                switch(world){
                    case SKY -> {g.setColor(new Color(245,252,255,layer==0?40:73));g.fillOval(x,y,140,32);g.fillOval(x+30,y-18,63,45);g.fillOval(x+76,y-9,52,36);}
                    case FOREST -> {g.setColor(new Color(6,34,35,layer==0?60:110));g.fillRoundRect(x+25,y-100,16,h,12,12);g.fillOval(x-35,y-140,135,110);g.fillOval(x+20,y-110,95,85);}
                    case LAVA -> {g.setColor(new Color(38,18,35,layer==0?55:95));g.fillPolygon(new int[]{x-55,x+45,x+130},new int[]{h,y-100,h},3);g.setColor(new Color(255,127,61,40));g.drawLine(x+45,y-100,x+73,y+40);}
                    case COSMIC -> {g.setColor(new Color(166,132,249,35));g.fillOval(x,y,94,94);g.setColor(new Color(203,181,255,48));g.drawOval(x-14,y+34,123,25);}
                    case CLASSIC -> {g.setColor(new Color(95,210,206,22));g.drawRoundRect(x,y,80,120,22,22);g.drawRoundRect(x+12,y+12,56,96,16,16);}
                }
            }
        }
        for(int i=0;i<45;i++){int x=Math.floorMod(i*137+19,w),y=Math.floorMod(i*97+(int)(-camera*.16+time*(world==World.LAVA?-12:5)),h);int alpha=30+(int)(24*(1+Math.sin(time*2+i)));Color a=accent(world);g.setColor(new Color(a.getRed(),a.getGreen(),a.getBlue(),alpha));int r=i%5==0?3:2;g.fillOval(x,y,r,r);}
    }
    static void platform(Graphics2D g,int x,int y,int w,int h,Color top,boolean upside){
        if(w<=0||h<=0)return;g.setColor(new Color(0,0,0,65));g.fillRoundRect(x+1,y+3,w,h,9,9);
        g.setPaint(new GradientPaint(x,y,top.darker(),x,y+h,top.darker().darker()));g.fillRoundRect(x,y,w,h,8,8);
        g.setColor(top);g.fillRoundRect(x,upside?y+h-5:y,w,5,7,7);g.setColor(new Color(255,255,255,95));g.drawLine(x+5,upside?y+h-3:y+1,x+w-6,upside?y+h-3:y+1);
        g.setColor(new Color(0,0,0,45));for(int i=12;i<w-6;i+=16)g.drawLine(x+i,y+7,x+i-3,y+h-2);
    }
    static void mascot(Graphics2D original,int x,int y,Color tint,boolean inverted,double vy,double time){
        Graphics2D g=(Graphics2D)original.create();try{g.translate(x+16,y+20);if(inverted)g.rotate(Math.PI);double stretch=1+Math.min(.09,Math.abs(vy)/7000);g.scale(1/stretch,stretch);g.translate(-16,-20);
        g.setComposite(AlphaComposite.SrcOver.derive(tint.getAlpha()/255f));Color base=new Color(tint.getRed(),tint.getGreen(),tint.getBlue());
        g.setColor(new Color(16,29,49));g.fillRoundRect(2,4,28,34,15,15);g.setPaint(new GradientPaint(0,4,base.brighter(),0,36,base.darker()));g.fillRoundRect(4,5,24,30,13,13);
        g.setColor(new Color(255,247,219));g.fillOval(7,10,18,17);g.setColor(new Color(24,40,59));int eye=(Math.floorMod((int)(time*60),180)<7?2:6);g.fillRoundRect(10,14,3,eye,3,3);g.fillRoundRect(19,14,3,eye,3,3);g.drawArc(13,19,7,5,180,180);
        g.setColor(new Color(27,108,122));g.fillRoundRect(4,26,24,5,4,4);g.fillRoundRect(2,28,8,9,4,4);g.setColor(new Color(18,39,58));g.fillRoundRect(3,34,11,5,4,4);g.fillRoundRect(18,34,11,5,4,4);
        g.setColor(new Color(255,255,255,130));g.fillOval(7,7,5,3);
        }finally{g.dispose();}
    }
    static void gem(Graphics2D g,int x,int y,double t){int cy=y+7+(int)(2*Math.sin(t*4+x));g.setColor(new Color(255,198,74,40));g.fillOval(x-5,cy-12,24,24);g.setColor(new Color(255,195,64));g.fillPolygon(new int[]{x+7,x+14,x+7,x},new int[]{cy-7,cy,cy+7,cy},4);g.setColor(new Color(255,248,195));g.fillPolygon(new int[]{x+7,x+7,x},new int[]{cy-7,cy+7,cy},3);}
}
