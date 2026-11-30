package com.adventureplatformer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.adventureplatformer.model.GameConfig;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FixedStepLoopTest {

    private static final double DT = GameConfig.FIXED_DT_SECONDS;

    @Test
    void executesSingleFixedStepForExactTimestep() {
        FixedStepLoop loop = new FixedStepLoop(DT, GameConfig.MAX_CATCHUP_UPDATES);
        List<Double> recordedSteps = new ArrayList<>();

        int steps = loop.stepFrame(DT, false, recordedSteps::add);

        assertEquals(1, steps);
        assertEquals(1, recordedSteps.size());
        assertEquals(DT, recordedSteps.get(0), 1e-12);
        assertEquals(0.0, loop.getAccumulatorSeconds(), 1e-12);
    }

    @Test
    void accumulatesFractionalTimeAcrossFramesBeforeStepping() {
        FixedStepLoop loop = new FixedStepLoop(DT, GameConfig.MAX_CATCHUP_UPDATES);
        List<Double> recordedSteps = new ArrayList<>();

        int firstSteps = loop.stepFrame(DT * 0.4, false, recordedSteps::add);
        assertEquals(0, firstSteps);
        assertEquals(DT * 0.4, loop.getAccumulatorSeconds(), 1e-12);

        int secondSteps = loop.stepFrame(DT * 0.7, false, recordedSteps::add);
        assertEquals(1, secondSteps);
        assertEquals(1, recordedSteps.size());
        assertEquals(DT * 0.1, loop.getAccumulatorSeconds(), 1e-12);
    }

    @Test
    void capsExcessiveElapsedTimeAtThreeCatchUpUpdatesWhilePreservingFractionalAccumulator() {
        FixedStepLoop loop = new FixedStepLoop(DT, GameConfig.MAX_CATCHUP_UPDATES);
        List<Double> recordedSteps = new ArrayList<>();

        // Seed a valid fractional accumulator (< 1 step).
        int initialSteps = loop.stepFrame(DT * 0.5, false, recordedSteps::add);
        assertEquals(0, initialSteps);
        assertEquals(DT * 0.5, loop.getAccumulatorSeconds(), 1e-12);

        // Large elapsed spike should clamp to 3 * DT, execute 3 steps, and preserve the 0.5 * DT remainder.
        int spikeSteps = loop.stepFrame(1.5, false, recordedSteps::add);
        assertEquals(3, spikeSteps);
        assertEquals(3, recordedSteps.size());
        assertEquals(DT * 0.5, loop.getAccumulatorSeconds(), 1e-12);

        // Next half-step completes the preserved fractional remainder.
        int nextSteps = loop.stepFrame(DT * 0.5, false, recordedSteps::add);
        assertEquals(1, nextSteps);
        assertEquals(4, recordedSteps.size());
    }

    @Test
    void pausedSimulationSkipsUpdatesAndClearsAccumulator() {
        FixedStepLoop loop = new FixedStepLoop(DT, GameConfig.MAX_CATCHUP_UPDATES);
        List<Double> recordedSteps = new ArrayList<>();

        loop.stepFrame(DT * 0.6, false, recordedSteps::add);
        assertEquals(DT * 0.6, loop.getAccumulatorSeconds(), 1e-12);

        int pausedSteps = loop.stepFrame(DT * 5.0, true, recordedSteps::add);
        assertEquals(0, pausedSteps);
        assertEquals(0, recordedSteps.size());
        assertEquals(0.0, loop.getAccumulatorSeconds(), 1e-12);
    }

    @Test
    void resumingAfterPauseDoesNotReplayPausedTime() {
        FixedStepLoop loop = new FixedStepLoop(DT, GameConfig.MAX_CATCHUP_UPDATES);
        List<Double> recordedSteps = new ArrayList<>();

        // Accumulate partial frame, pause for a long period, then resume with one normal frame.
        loop.stepFrame(DT * 0.8, false, recordedSteps::add);
        assertEquals(0, loop.stepFrame(10.0, true, recordedSteps::add));

        int resumeSteps = loop.stepFrame(DT, false, recordedSteps::add);
        assertEquals(1, resumeSteps);
        assertEquals(1, recordedSteps.size());
        assertEquals(0.0, loop.getAccumulatorSeconds(), 1e-12);
    }

    @Test
    void safelyIgnoresInvalidElapsedTimeInputs() {
        FixedStepLoop loop = new FixedStepLoop(DT, GameConfig.MAX_CATCHUP_UPDATES);
        List<Double> recordedSteps = new ArrayList<>();

        loop.stepFrame(DT * 0.5, false, recordedSteps::add);

        assertEquals(0, loop.stepFrame(0.0, false, recordedSteps::add));
        assertEquals(0, loop.stepFrame(-0.05, false, recordedSteps::add));
        assertEquals(0, loop.stepFrame(Double.NaN, false, recordedSteps::add));
        assertEquals(0, loop.stepFrame(Double.POSITIVE_INFINITY, false, recordedSteps::add));
        assertEquals(0, loop.stepFrame(Double.NEGATIVE_INFINITY, false, recordedSteps::add));
        assertEquals(DT * 0.5, loop.getAccumulatorSeconds(), 1e-12);
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        assertThrows(IllegalArgumentException.class, () -> new FixedStepLoop(0.0, 3));
        assertThrows(IllegalArgumentException.class, () -> new FixedStepLoop(-1.0, 3));
        assertThrows(IllegalArgumentException.class, () -> new FixedStepLoop(Double.NaN, 3));
        assertThrows(IllegalArgumentException.class, () -> new FixedStepLoop(DT, 0));
    }
}
