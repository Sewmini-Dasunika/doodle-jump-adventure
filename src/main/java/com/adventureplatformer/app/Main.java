package com.adventureplatformer.app;

import com.adventureplatformer.controller.InputBinder;
import com.adventureplatformer.controller.InputState;
import com.adventureplatformer.engine.SwingGameLoop;
import com.adventureplatformer.engine.ClassicGame;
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
        SwingUtilities.invokeLater(Main::createAndShowUi);
    }

    private static void createAndShowUi() {
        SimulationState simulationState = new SimulationState();
        InputState inputState = new InputState();
        ClassicGame game = new ClassicGame(System.nanoTime());
        game.openMenu();
        GamePanel gamePanel = new GamePanel(simulationState, game);
        InputBinder.bind(gamePanel, inputState);

        SwingGameLoop gameLoop = new SwingGameLoop(simulationState, inputState, gamePanel, game);

        JFrame frame = new JFrame(GameConfig.WINDOW_TITLE);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setResizable(false);
        frame.setContentPane(gamePanel);
        frame.pack();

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
