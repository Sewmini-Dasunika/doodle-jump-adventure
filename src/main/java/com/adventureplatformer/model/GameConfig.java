package com.adventureplatformer.model;

/**
 * Immutable baseline configuration constants for the application foundation
 * and preliminary gameplay tuning values for later milestones.
 */
public final class GameConfig {

    public static final String WINDOW_TITLE = "Doodle Jump - Adventure Platformer (Custom Level Editor)";

    public static final int VIEWPORT_WIDTH = 480;
    public static final int VIEWPORT_HEIGHT = 750;

    public static final int TARGET_UPS = 60;
    public static final double FIXED_DT_SECONDS = 1.0 / TARGET_UPS;
    public static final int MAX_CATCHUP_UPDATES = 3;
    public static final double MAX_FRAME_DELTA_SECONDS = FIXED_DT_SECONDS * MAX_CATCHUP_UPDATES;
    public static final int TIMER_DELAY_MS = 16;

    // Preliminary physics constants for Milestone 2+ (subject to gameplay balancing).
    public static final int PLAYER_WIDTH = 32;
    public static final int PLAYER_HEIGHT = 40;
    public static final double PLAYER_SPEED_X = 260.0;
    public static final double GRAVITY = 1500.0;
    public static final double BOUNCE_VELOCITY = -650.0;
    public static final int PLATFORM_WIDTH = 90;
    public static final int PLATFORM_HEIGHT = 14;

    private GameConfig() {
    }
}
