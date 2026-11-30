package com.adventureplatformer.view;

import com.adventureplatformer.controller.InputState;
import com.adventureplatformer.model.GameConfig;
import com.adventureplatformer.model.GameModeState;
import com.adventureplatformer.model.SimulationState;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Locale;
import java.util.Objects;
import javax.swing.JPanel;

/**
 * Read-only Swing rendering surface displaying the Milestone 1 foundation debug view.
 */
public final class GamePanel extends JPanel {

    private static final Color BACKGROUND_COLOR = new Color(20, 24, 34);
    private static final Color CARD_COLOR = new Color(31, 37, 52);
    private static final Color BORDER_COLOR = new Color(70, 82, 110);
    private static final Color TEXT_PRIMARY = new Color(235, 240, 248);
    private static final Color TEXT_MUTED = new Color(165, 178, 200);
    private static final Color ACTIVE_RUNNING = new Color(72, 199, 142);
    private static final Color ACTIVE_PAUSED = new Color(245, 185, 66);
    private static final Color KEY_ACTIVE = new Color(79, 157, 255);
    private static final Color KEY_INACTIVE = new Color(50, 58, 78);

    private final SimulationState state;
    private final InputState inputState;

    public GamePanel(SimulationState state, InputState inputState) {
        this.state = Objects.requireNonNull(state, "state must not be null");
        this.inputState = Objects.requireNonNull(inputState, "inputState must not be null");
        setPreferredSize(new Dimension(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT));
        setBackground(BACKGROUND_COLOR);
        setDoubleBuffered(true);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            drawHeader(g2);
            drawSimulationCard(g2);
            drawInputCard(g2);
            drawFooter(g2);
        } finally {
            g2.dispose();
        }
    }

    private void drawHeader(Graphics2D g2) {
        g2.setColor(TEXT_PRIMARY);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        g2.drawString("Doodle Jump - Adventure", 28, 52);

        g2.setColor(TEXT_MUTED);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        g2.drawString("Milestone 1: Application Foundation (Read-Only View)", 28, 76);
        g2.drawString("Viewport: " + getWidth() + " x " + getHeight() + " px", 28, 98);
    }

    private void drawSimulationCard(Graphics2D g2) {
        int x = 28;
        int y = 128;
        int w = GameConfig.VIEWPORT_WIDTH - 56;
        int h = 176;

        drawCard(g2, x, y, w, h, "SIMULATION STATUS");

        GameModeState mode = state.getMode();
        Color modeColor = switch (mode) {
            case RUNNING -> ACTIVE_RUNNING;
            case PAUSED -> ACTIVE_PAUSED;
            case READY -> TEXT_MUTED;
        };

        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        g2.setColor(TEXT_MUTED);
        g2.drawString("State:", x + 20, y + 66);
        g2.setColor(modeColor);
        g2.drawString(mode.name(), x + 170, y + 66);

        g2.setColor(TEXT_MUTED);
        g2.drawString("Tick Count:", x + 20, y + 102);
        g2.setColor(TEXT_PRIMARY);
        g2.drawString(Long.toString(state.getTickCount()), x + 170, y + 102);

        g2.setColor(TEXT_MUTED);
        g2.drawString("Elapsed Time:", x + 20, y + 138);
        g2.setColor(TEXT_PRIMARY);
        g2.drawString(String.format(Locale.ROOT, "%.3f s", state.getElapsedSimSeconds()), x + 170, y + 138);
    }

    private void drawInputCard(Graphics2D g2) {
        int x = 28;
        int y = 328;
        int w = GameConfig.VIEWPORT_WIDTH - 56;
        int h = 216;

        drawCard(g2, x, y, w, h, "MOVEMENT INPUT INDICATORS");

        drawKeyPill(g2, x + 20, y + 54, 180, 44, "LEFT (Any)", inputState.isLeftHeld());
        drawKeyPill(g2, x + 224, y + 54, 180, 44, "RIGHT (Any)", inputState.isRightHeld());

        drawKeyPill(g2, x + 20, y + 114, 84, 38, "Key A", inputState.isAPressed());
        drawKeyPill(g2, x + 116, y + 114, 84, 38, "Left", inputState.isLeftArrowPressed());
        drawKeyPill(g2, x + 224, y + 114, 84, 38, "Key D", inputState.isDPressed());
        drawKeyPill(g2, x + 320, y + 114, 84, 38, "Right", inputState.isRightArrowPressed());

        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g2.setColor(TEXT_MUTED);
        g2.drawString("Overlapping keys stay active until all bound keys release.", x + 20, y + 184);
    }

    private void drawFooter(Graphics2D g2) {
        g2.setColor(TEXT_MUTED);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        g2.drawString("Controls: A / Left Arrow | D / Right Arrow | Esc (Pause/Resume)", 28, 704);
        g2.drawString("Fixed step: 1/60 s | Max catch-up: 3 updates/callback", 28, 726);
    }

    private void drawCard(Graphics2D g2, int x, int y, int w, int h, String title) {
        g2.setColor(CARD_COLOR);
        g2.fillRoundRect(x, y, w, h, 14, 14);
        g2.setColor(BORDER_COLOR);
        g2.drawRoundRect(x, y, w, h, 14, 14);

        g2.setColor(TEXT_MUTED);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        g2.drawString(title, x + 20, y + 28);
    }

    private void drawKeyPill(Graphics2D g2, int x, int y, int w, int h, String label, boolean active) {
        g2.setColor(active ? KEY_ACTIVE : KEY_INACTIVE);
        g2.fillRoundRect(x, y, w, h, 10, 10);
        g2.setColor(active ? TEXT_PRIMARY : BORDER_COLOR);
        g2.drawRoundRect(x, y, w, h, 10, 10);

        g2.setColor(TEXT_PRIMARY);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g2.drawString(label, x + 12, y + (h / 2) + 5);
    }
}
