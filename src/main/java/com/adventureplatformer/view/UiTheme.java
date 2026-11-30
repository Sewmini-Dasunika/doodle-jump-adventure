package com.adventureplatformer.view;
import javax.swing.*;
import java.awt.*;
/** Shared native Swing theme, with a safe fallback if Nimbus is unavailable. */
public final class UiTheme {
    private UiTheme(){}
    private static final String FAMILY=java.util.Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()).contains("Segoe UI")?"Segoe UI":Font.SANS_SERIF;
    private static Font load(String file,String family){
        try(var in=UiTheme.class.getResourceAsStream("/fonts/"+file)){
            if(in!=null)return Font.createFont(Font.TRUETYPE_FONT,in);
        }catch(Exception e){System.err.println("Could not load font: "+file);}
        return new Font(family,Font.PLAIN,14);
    }
    private static final Font DISPLAY=load("LilitaOne.ttf",FAMILY), BODY=load("NunitoSans.ttf",FAMILY);
    public static Font font(int style,int size){return BODY.deriveFont(style,(float)size);}
    public static Font display(int size){return DISPLAY.deriveFont(DISPLAY.getFamily().equals(FAMILY)?Font.BOLD:Font.PLAIN,(float)size);}
    public static Font fitted(Graphics2D g,Font font,String text,int maxWidth){
        while(font.getSize2D()>10 && g.getFontMetrics(font).stringWidth(text)>maxWidth)font=font.deriveFont(font.getSize2D()-1);
        return font;
    }
    public static void install(){try{for(var laf:UIManager.getInstalledLookAndFeels())if(laf.getName().equals("Nimbus")){UIManager.setLookAndFeel(laf.getClassName());break;}
        UIManager.put("defaultFont",new javax.swing.plaf.FontUIResource(font(Font.PLAIN,13)));
        UIManager.put("control",new Color(53,48,83)); UIManager.put("nimbusBase",new Color(78,67,122));UIManager.put("nimbusLightBackground",new Color(31,28,58));UIManager.put("text",new Color(235,244,255));UIManager.put("nimbusSelectionBackground",new Color(46,114,141));UIManager.put("nimbusFocus",new Color(88,218,194));UIManager.put("info",new Color(53,48,83));
    }catch(Exception e){System.err.println("UI theme unavailable; using default Swing appearance.");}}
}
