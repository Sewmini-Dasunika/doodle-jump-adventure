package com.adventureplatformer.model;

import java.util.Objects;

/**
 * Minimal simulation state for Milestone 1 foundation verification.
 */
public final class SimulationState {

    private GameModeState mode;
    private long tickCount;
    private double elapsedSimSeconds;

    public SimulationState() {
        this(GameModeState.READY);
    }

    public SimulationState(GameModeState initialMode) {
        this.mode = Objects.requireNonNull(initialMode, "initialMode must not be null");
        this.tickCount = 0L;
        this.elapsedSimSeconds = 0.0;
    }

    public GameModeState getMode() {
        return mode;
    }

    /**
     * Transitions the simulation into {@link GameModeState#RUNNING} when starting the loop.
     */
    public void startRunning() {
        if (mode == GameModeState.READY) {
            mode = GameModeState.RUNNING;
        }
    }

    /**
     * Toggles between {@link GameModeState#RUNNING} and {@link GameModeState#PAUSED}.
     */
    public void togglePause() {
        if (mode == GameModeState.RUNNING) {
            mode = GameModeState.PAUSED;
        } else if (mode == GameModeState.PAUSED) {
            mode = GameModeState.RUNNING;
        }
    }

    /**
     * Advances tick count and simulated time only while {@link GameModeState#RUNNING}.
     *
     * @param dtSeconds fixed timestep duration in seconds
     */
    public void advanceTick(double dtSeconds) {
        if (mode != GameModeState.RUNNING) {
            return;
        }
        if (!Double.isFinite(dtSeconds) || dtSeconds <= 0.0) {
            throw new IllegalArgumentException("dtSeconds must be finite and positive: " + dtSeconds);
        }
        tickCount++;
        elapsedSimSeconds += dtSeconds;
    }

    public void recoverFromGameOver(){if(mode==GameModeState.GAME_OVER)mode=GameModeState.RUNNING;}
    public void endGame(){mode=GameModeState.GAME_OVER;}
    public void restart(){mode=GameModeState.RUNNING;tickCount=0;elapsedSimSeconds=0;}

    public long getTickCount() {
        return tickCount;
    }

    public double getElapsedSimSeconds() {
        return elapsedSimSeconds;
    }
}
