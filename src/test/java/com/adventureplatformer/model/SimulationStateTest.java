package com.adventureplatformer.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SimulationStateTest {

    @Test
    void startsInReadyAndTransitionsToRunningWhenStarted() {
        SimulationState state = new SimulationState();
        assertEquals(GameModeState.READY, state.getMode());

        // Should not advance while READY.
        state.advanceTick(GameConfig.FIXED_DT_SECONDS);
        assertEquals(0L, state.getTickCount());
        assertEquals(0.0, state.getElapsedSimSeconds(), 1e-12);

        state.startRunning();
        assertEquals(GameModeState.RUNNING, state.getMode());
    }

    @Test
    void advancesTicksAndElapsedTimeOnlyWhileRunning() {
        SimulationState state = new SimulationState();
        state.startRunning();

        state.advanceTick(GameConfig.FIXED_DT_SECONDS);
        state.advanceTick(GameConfig.FIXED_DT_SECONDS);

        assertEquals(2L, state.getTickCount());
        assertEquals(GameConfig.FIXED_DT_SECONDS * 2.0, state.getElapsedSimSeconds(), 1e-12);
    }

    @Test
    void pauseStopsAdvancementAndResumeContinuesFromPriorTotals() {
        SimulationState state = new SimulationState();
        state.startRunning();

        state.advanceTick(GameConfig.FIXED_DT_SECONDS);
        state.togglePause();
        assertEquals(GameModeState.PAUSED, state.getMode());

        state.advanceTick(GameConfig.FIXED_DT_SECONDS);
        assertEquals(1L, state.getTickCount());
        assertEquals(GameConfig.FIXED_DT_SECONDS, state.getElapsedSimSeconds(), 1e-12);

        state.togglePause();
        assertEquals(GameModeState.RUNNING, state.getMode());

        state.advanceTick(GameConfig.FIXED_DT_SECONDS);
        assertEquals(2L, state.getTickCount());
        assertEquals(GameConfig.FIXED_DT_SECONDS * 2.0, state.getElapsedSimSeconds(), 1e-12);
    }

    @Test
    void rejectsNonPositiveOrNonFiniteDeltaWhenRunning() {
        SimulationState state = new SimulationState();
        state.startRunning();

        assertThrows(IllegalArgumentException.class, () -> state.advanceTick(0.0));
        assertThrows(IllegalArgumentException.class, () -> state.advanceTick(-0.1));
        assertThrows(IllegalArgumentException.class, () -> state.advanceTick(Double.NaN));
    }
}
