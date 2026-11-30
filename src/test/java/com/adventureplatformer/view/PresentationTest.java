package com.adventureplatformer.view;
import com.adventureplatformer.engine.*;
import com.adventureplatformer.model.*;
import com.adventureplatformer.custom.CustomLevel;
import org.junit.jupiter.api.Test;
import java.awt.image.BufferedImage;
import javax.sound.sampled.AudioSystem;
import static org.junit.jupiter.api.Assertions.*;
class PresentationTest {
    private BufferedImage render(GamePanel panel){panel.setSize(480,750);var image=new BufferedImage(480,750,BufferedImage.TYPE_INT_RGB);var g=image.createGraphics();try{panel.paint(g);}finally{g.dispose();}return image;}
    @Test void everyWorldRendersWithoutMutatingSimulation(){var state=new SimulationState();var game=new ClassicGame(42);var panel=new GamePanel(state,game);for(World world:World.values()){game.selectWorld(world);var p=game.player();double x=p.x(),y=p.y();int score=game.score();var image=render(panel);assertNotEquals(0,image.getRGB(200,200)&0xffffff);assertEquals(x,p.x());assertEquals(y,p.y());assertEquals(score,game.score());}}
    @Test void menuAndCustomRender(){var game=new ClassicGame(42);var panel=new GamePanel(new SimulationState(),game);game.openMenu();assertNotNull(render(panel));game.startCustom(CustomLevel.example());assertNotNull(render(panel));}
    @Test void allAudioResourcesDecode() throws Exception {for(String name:new String[]{"music","bounce","gem","switch","rewind","clone","fall","win"}){try(var raw=getClass().getResourceAsStream("/audio/"+name+".wav")){assertNotNull(raw);try(var stream=AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(raw))){assertTrue(stream.getFrameLength()>0);assertEquals(22050f,stream.getFormat().getSampleRate());}}}}
}
