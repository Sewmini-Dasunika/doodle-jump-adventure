package com.adventureplatformer.app;

import com.adventureplatformer.controller.InputBinder;
import com.adventureplatformer.analytics.*;
import com.adventureplatformer.view.AnalyticsDialog;
import com.adventureplatformer.controller.InputState;
import com.adventureplatformer.engine.SwingGameLoop;
import com.adventureplatformer.engine.ClassicGame;
import com.adventureplatformer.engine.CampaignProgress;
import com.adventureplatformer.engine.ProgressStore;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import com.adventureplatformer.model.GameConfig;
import com.adventureplatformer.model.SimulationState;
import com.adventureplatformer.view.GamePanel;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Application entry point assembling the Swing window and foundation loop on the EDT.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ProgressStore store=new ProgressStore(Path.of(System.getProperty("user.home"),".doodle-jump-adventure","campaign.txt"));
        int completed=0;
        try{completed=store.load();}catch(java.io.IOException e){System.err.println("Campaign load failed: "+e.getMessage());}
        CampaignProgress progress=new CampaignProgress(completed);
        var writer=Executors.newSingleThreadExecutor();
        SwingUtilities.invokeLater(() -> createAndShowUi(progress,n -> writer.execute(() -> {
            try{store.save(n);}catch(java.io.IOException e){System.err.println("Campaign save failed: "+e.getMessage());}
        }),writer::shutdown));
    }

    private static void createAndShowUi(CampaignProgress progress,java.util.function.IntConsumer save,Runnable closeWriter) {
        com.adventureplatformer.view.UiTheme.install();
        SimulationState simulationState = new SimulationState();
        InputState inputState = new InputState();
        ClassicGame game = new ClassicGame(System.nanoTime(),progress,save);
        game.openMenu();
        AnalyticsService analytics=new AnalyticsService(new SessionStore(Path.of(System.getProperty("user.home"),".doodle-jump-adventure","sessions.tsv")),MySqlStore.fromEnvironment(),progress.completed());
        game.setSessionSink(session -> analytics.record(session,progress.completed()));
        GamePanel gamePanel = new GamePanel(simulationState, game);
        InputBinder.bind(gamePanel, inputState);

        SwingGameLoop gameLoop = new SwingGameLoop(simulationState, inputState, gamePanel, game);

        JFrame frame = new JFrame(GameConfig.WINDOW_TITLE);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setResizable(false);
        frame.setContentPane(gamePanel);
        frame.pack();
        gamePanel.getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(javax.swing.KeyStroke.getKeyStroke("released F2"),"sound");
        gamePanel.getActionMap().put("sound",new javax.swing.AbstractAction(){public void actionPerformed(java.awt.event.ActionEvent e){boolean mute=gameLoop.audio().toggleMute();frame.setTitle(GameConfig.WINDOW_TITLE+(mute?" [Muted]":""));}});
        gamePanel.addMouseListener(new java.awt.event.MouseAdapter(){@Override public void mousePressed(java.awt.event.MouseEvent e){if(!game.menu())return;int x=e.getX(),y=e.getY();if(x>=24&&x<gamePanel.getWidth()-24&&y>=115&&y<640){int i=(y-115)/105;if((y-115)%105<88){inputState.setWorldKey(i,true);inputState.setWorldKey(i,false);}}else if(x>=24&&x<gamePanel.getWidth()-24&&y>=gamePanel.getHeight()-80&&y<gamePanel.getHeight()-42){String action=x<gamePanel.getWidth()/2?"editor":"analytics";gamePanel.getActionMap().get(action).actionPerformed(new java.awt.event.ActionEvent(gamePanel,0,action));}}});
        gamePanel.getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(javax.swing.KeyStroke.getKeyStroke("pressed T"),"analytics");
        gamePanel.getActionMap().put("analytics",new javax.swing.AbstractAction(){
            @Override public void actionPerformed(java.awt.event.ActionEvent e){
                if(!game.menu())return;
                AnalyticsDialog.show(frame,analytics,progress.completed());
            }
        });

        var editor=new com.adventureplatformer.view.LevelEditorDialog();
        gamePanel.getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(javax.swing.KeyStroke.getKeyStroke("pressed E"),"editor");
        gamePanel.getActionMap().put("editor",new javax.swing.AbstractAction(){
            @Override public void actionPerformed(java.awt.event.ActionEvent e){
                if(!game.menu())return;
                gameLoop.stop();inputState.clearHeldInputs();
                try{var level=editor.show(frame);if(level!=null){game.startCustom(level);simulationState.restart();}}
                finally{inputState.clearHeldInputs();gameLoop.start();gamePanel.requestFocusInWindow();gamePanel.repaint();}
            }
        });

        Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        Dimension frameSize = frame.getSize();
        reportDisplayFit(frameSize, gamePanel.getSize(), maxBounds);

        int posX = Math.max(maxBounds.x, maxBounds.x + (maxBounds.width - frameSize.width) / 2);
        int posY = Math.max(maxBounds.y, maxBounds.y + (maxBounds.height - frameSize.height) / 2);
        frame.setLocation(posX, posY);

        frame.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                inputState.clearHeldInputs();
            }
        });

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                gameLoop.stop();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                gameLoop.stop();
                gameLoop.audio().close();
                game.finishAttempt();
                analytics.close();
                closeWriter.run();
            }
        });

        frame.setVisible(true);
        gamePanel.requestFocusInWindow();
        gameLoop.start();
    }

    private static void reportDisplayFit(Dimension frameSize, Dimension viewportSize, Rectangle maxBounds) {
        boolean clipsWidth = frameSize.width > maxBounds.width;
        boolean clipsHeight = frameSize.height > maxBounds.height;

        System.out.printf(
                "Viewport=%dx%d, Window=%dx%d, AvailableDisplay=%dx%d%n",
                viewportSize.width,
                viewportSize.height,
                frameSize.width,
                frameSize.height,
                maxBounds.width,
                maxBounds.height);

        if (clipsWidth || clipsHeight) {
            System.err.printf(
                    "WARNING: Window (%dx%d) exceeds available display bounds (%dx%d); clipping may occur.%n",
                    frameSize.width,
                    frameSize.height,
                    maxBounds.width,
                    maxBounds.height);
        }
    }
}
