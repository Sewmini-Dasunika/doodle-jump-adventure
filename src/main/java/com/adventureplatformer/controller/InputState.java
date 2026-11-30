package com.adventureplatformer.controller;

/**
 * Pure Java keyboard input state tracking individual physical keys so overlapping
 * bindings (for example A and Left Arrow) remain active until all bound keys release,
 * while suppressing keyboard auto-repeat on pause toggles.
 */
public final class InputState {

    private boolean aPressed;
    private boolean leftArrowPressed;
    private boolean dPressed;
    private boolean rightArrowPressed;

    private int worldRequest=-1;
    private final boolean[] worldKeys=new boolean[6];
    public void setWorldKey(int index,boolean down){if(down&&!worldKeys[index])worldRequest=index;worldKeys[index]=down;}
    public int consumeWorldRequest(){int result=worldRequest;worldRequest=-1;return result;}
    private boolean restartKeyDown, restartRequested;
    private boolean pauseKeyDown;
    private boolean pauseRequested;
    private boolean gravityDown, gravityRequested, rewindHeld, cloneDown, cloneRequested;

    public void setAPressed(boolean pressed) {
        this.aPressed = pressed;
    }

    public void setLeftArrowPressed(boolean pressed) {
        this.leftArrowPressed = pressed;
    }

    public void setDPressed(boolean pressed) {
        this.dPressed = pressed;
    }

    public void setRightArrowPressed(boolean pressed) {
        this.rightArrowPressed = pressed;
    }

    public boolean isAPressed() {
        return aPressed;
    }

    public boolean isLeftArrowPressed() {
        return leftArrowPressed;
    }

    public boolean isDPressed() {
        return dPressed;
    }

    public boolean isRightArrowPressed() {
        return rightArrowPressed;
    }

    public boolean isLeftHeld() {
        return aPressed || leftArrowPressed;
    }

    public boolean isRightHeld() {
        return dPressed || rightArrowPressed;
    }

    /**
     * Records a pause key press or release, ignoring OS key auto-repeat while held.
     */
    public void setPauseKeyDown(boolean down) {
        if (down) {
            if (!pauseKeyDown) {
                pauseRequested = true;
            }
            pauseKeyDown = true;
        } else {
            pauseKeyDown = false;
        }
    }

    public boolean isPauseKeyDown() {
        return pauseKeyDown;
    }

    /**
     * Consumes a pending pause toggle request once.
     */
    public boolean consumePauseRequest() {
        if (!pauseRequested) {
            return false;
        }
        pauseRequested = false;
        return true;
    }

    /**
     * Clears all held movement flags, pause key state, and pending pause requests.
     */
    public void setRestartKeyDown(boolean down) {
        if(down && !restartKeyDown) restartRequested=true;
        restartKeyDown=down;
    }
    public boolean consumeRestartRequest(){boolean requested=restartRequested;restartRequested=false;return requested;}

    public void setGravityKeyDown(boolean down) {
        if (down && !gravityDown) gravityRequested = true;
        gravityDown = down;
    }
    public boolean consumeGravityRequest() { boolean r = gravityRequested; gravityRequested = false; return r; }
    public void setRewindHeld(boolean held) { rewindHeld = held; }
    public boolean isRewindHeld() { return rewindHeld; }
    public void setCloneKeyDown(boolean down) {
        if (down && !cloneDown) cloneRequested = true;
        cloneDown = down;
    }
    public boolean consumeCloneRequest() { boolean r = cloneRequested; cloneRequested = false; return r; }
    public void clearAbilityRequests() { gravityRequested = false; cloneRequested = false; }

    public void clearHeldInputs() {
        java.util.Arrays.fill(worldKeys,false); worldRequest=-1;
        gravityDown = gravityRequested = rewindHeld = cloneDown = cloneRequested = false;
        restartKeyDown=false; restartRequested=false;
        aPressed = false;
        leftArrowPressed = false;
        dPressed = false;
        rightArrowPressed = false;
        pauseKeyDown = false;
        pauseRequested = false;
    }
}
