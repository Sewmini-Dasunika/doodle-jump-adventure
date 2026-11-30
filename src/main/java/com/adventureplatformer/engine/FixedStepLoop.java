package com.adventureplatformer.engine;

import java.util.Objects;
import java.util.function.DoubleConsumer;

/**
 * Pure Java fixed-timestep accumulator with bounded catch-up and safe handling
 * of invalid or paused elapsed-time inputs.
 */
public final class FixedStepLoop {

    private static final double STEP_EPSILON = 1e-9;

    private final double fixedDtSeconds;
    private final int maxCatchUpSteps;
    private final double maxFrameDeltaSeconds;
    private double accumulatorSeconds;

    public FixedStepLoop(double fixedDtSeconds, int maxCatchUpSteps) {
        if (!Double.isFinite(fixedDtSeconds) || fixedDtSeconds <= 0.0) {
            throw new IllegalArgumentException("fixedDtSeconds must be finite and positive: " + fixedDtSeconds);
        }
        if (maxCatchUpSteps < 1) {
            throw new IllegalArgumentException("maxCatchUpSteps must be >= 1: " + maxCatchUpSteps);
        }
        this.fixedDtSeconds = fixedDtSeconds;
        this.maxCatchUpSteps = maxCatchUpSteps;
        this.maxFrameDeltaSeconds = fixedDtSeconds * maxCatchUpSteps;
        this.accumulatorSeconds = 0.0;
    }

    /**
     * Advances simulation in fixed increments for one callback frame.
     *
     * @param frameDeltaSeconds elapsed wall-clock seconds since previous callback
     * @param paused            whether simulation advancement is paused
     * @param stepAction        callback invoked once per fixed simulation step
     * @return number of fixed simulation steps executed
     */
    public int stepFrame(double frameDeltaSeconds, boolean paused, DoubleConsumer stepAction) {
        Objects.requireNonNull(stepAction, "stepAction must not be null");

        if (paused) {
            accumulatorSeconds = 0.0;
            return 0;
        }
        if (!Double.isFinite(frameDeltaSeconds) || frameDeltaSeconds <= 0.0) {
            return 0;
        }

        double clampedDelta = Math.min(frameDeltaSeconds, maxFrameDeltaSeconds);
        accumulatorSeconds += clampedDelta;

        int steps = 0;
        while (steps < maxCatchUpSteps && accumulatorSeconds + STEP_EPSILON >= fixedDtSeconds) {
            stepAction.accept(fixedDtSeconds);
            accumulatorSeconds = Math.max(0.0, accumulatorSeconds - fixedDtSeconds);
            steps++;
        }

        // Guarantee remaining fractional accumulator stays strictly below one step
        // if the catch-up cap was reached.
        if (steps == maxCatchUpSteps && accumulatorSeconds + STEP_EPSILON >= fixedDtSeconds) {
            accumulatorSeconds = Math.max(0.0, fixedDtSeconds - STEP_EPSILON * 2.0);
        }

        return steps;
    }

    public void resetAccumulator() {
        accumulatorSeconds = 0.0;
    }

    public double getAccumulatorSeconds() {
        return accumulatorSeconds;
    }

    public double getFixedDtSeconds() {
        return fixedDtSeconds;
    }

    public int getMaxCatchUpSteps() {
        return maxCatchUpSteps;
    }
}
