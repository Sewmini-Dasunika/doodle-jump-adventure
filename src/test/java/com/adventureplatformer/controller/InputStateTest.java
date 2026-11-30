package com.adventureplatformer.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InputStateTest {

    @Test
    void tracksIndividualPressAndReleaseForLeftAndRight() {
        InputState input = new InputState();

        assertFalse(input.isLeftHeld());
        assertFalse(input.isRightHeld());

        input.setAPressed(true);
        assertTrue(input.isLeftHeld());
        assertFalse(input.isRightHeld());

        input.setAPressed(false);
        assertFalse(input.isLeftHeld());

        input.setRightArrowPressed(true);
        assertTrue(input.isRightHeld());

        input.setRightArrowPressed(false);
        assertFalse(input.isRightHeld());
    }

    @Test
    void keepsMovementActiveWhenOverlappingKeysPartiallyRelease() {
        InputState input = new InputState();

        input.setAPressed(true);
        input.setLeftArrowPressed(true);
        assertTrue(input.isLeftHeld());

        input.setAPressed(false);
        assertTrue(input.isLeftHeld());

        input.setLeftArrowPressed(false);
        assertFalse(input.isLeftHeld());

        input.setDPressed(true);
        input.setRightArrowPressed(true);
        input.setRightArrowPressed(false);
        assertTrue(input.isRightHeld());

        input.setDPressed(false);
        assertFalse(input.isRightHeld());
    }

    @Test
    void consumesPauseRequestOnceAndSuppressesAutoRepeat() {
        InputState input = new InputState();

        input.setPauseKeyDown(true);
        assertTrue(input.consumePauseRequest());
        assertFalse(input.consumePauseRequest());

        // Simulated OS keyboard auto-repeat while Escape stays held down.
        input.setPauseKeyDown(true);
        input.setPauseKeyDown(true);
        assertFalse(input.consumePauseRequest());

        // Releasing and pressing again re-arms pause request.
        input.setPauseKeyDown(false);
        input.setPauseKeyDown(true);
        assertTrue(input.consumePauseRequest());
        assertFalse(input.consumePauseRequest());
    }

    @Test
    void clearsHeldInputsAndPendingPauseRequests() {
        InputState input = new InputState();

        input.setAPressed(true);
        input.setLeftArrowPressed(true);
        input.setDPressed(true);
        input.setRightArrowPressed(true);
        input.setPauseKeyDown(true);

        input.clearHeldInputs();

        assertFalse(input.isLeftHeld());
        assertFalse(input.isRightHeld());
        assertFalse(input.isAPressed());
        assertFalse(input.isLeftArrowPressed());
        assertFalse(input.isDPressed());
        assertFalse(input.isRightArrowPressed());
        assertFalse(input.isPauseKeyDown());
        assertFalse(input.consumePauseRequest());
    }
}
