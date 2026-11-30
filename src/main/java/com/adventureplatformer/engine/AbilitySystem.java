package com.adventureplatformer.engine;

import com.adventureplatformer.model.*;
import java.util.List;

/** Fixed-step ability policy. Energy/cooldowns are never restored by rewind. */
public final class AbilitySystem {
    public static final int HISTORY_TICKS = 3 * GameConfig.TARGET_UPS;
    public static final int GRAVITY_TICKS = 2 * GameConfig.TARGET_UPS;
    public static final int CLONE_COOLDOWN_TICKS = 5 * GameConfig.TARGET_UPS;
    public static final int GRAVITY_COOLDOWN_TICKS = GameConfig.TARGET_UPS / 2;
    private final PlayerHistory history = new PlayerHistory(HISTORY_TICKS);
    private GravityDirection gravity = GravityDirection.DOWN;
    private double gravityEnergy = GRAVITY_TICKS, rewindEnergy = HISTORY_TICKS;
    private int gravityCooldown, cloneCooldown;
    private ShadowClone clone;
    private boolean rewinding, rewindBlocked;

    public void reset() {
        history.clear(); gravity = GravityDirection.DOWN;
        gravityEnergy = GRAVITY_TICKS; rewindEnergy = HISTORY_TICKS;
        gravityCooldown = cloneCooldown = 0; clone = null; rewinding = false; rewindBlocked = false;
    }
    public void record(Player player, double cameraTop) {
        history.record(PlayerSnapshot.capture(player, gravity, cameraTop));
    }
    public boolean toggleGravity() {
        if (gravity == GravityDirection.UP) {
            gravity = GravityDirection.DOWN; gravityCooldown = GRAVITY_COOLDOWN_TICKS; return true;
        }
        if (gravityCooldown > 0 || gravityEnergy < 1) return false;
        gravity = GravityDirection.UP;
        return true;
    }
    public boolean summonClone() {
        if (cloneCooldown > 0 || clone != null || history.size() < 15) return false;
        clone = new ShadowClone(history.copy());
        cloneCooldown = CLONE_COOLDOWN_TICKS;
        return true;
    }
    public boolean canRewind() { return !rewindBlocked && history.size() > 0 && rewindEnergy >= 1; }
    public void releaseRewind() { rewindBlocked = false; rewinding = false; }
    /** Returns the restored frame, or null if history/energy is exhausted. */
    public PlayerSnapshot rewind(Player player) {
        if (!canRewind()) { rewinding = false; rewindBlocked = true; return null; }
        PlayerSnapshot frame = history.pop();
        frame.restore(player);
        rewindEnergy -= 1;
        gravity = frame.gravity() == GravityDirection.UP && gravityEnergy < 1
                ? GravityDirection.DOWN : frame.gravity();
        // Rewinding cannot refund gravity use, revive a clone, or advance cooldowns.
        clone = null;
        rewinding = true;
        return frame;
    }
    public void beginForward(boolean rewindHeld) {
        rewinding = false;
        if (gravityCooldown > 0) gravityCooldown--;
        if (cloneCooldown > 0) cloneCooldown--;
        if (!rewindHeld) rewindEnergy = Math.min(HISTORY_TICKS, rewindEnergy + 0.25);
    }
    /** Resource drain occurs after the selected gravity has affected this step. */
    public void finishForward() {
        if (gravity == GravityDirection.UP) {
            gravityEnergy = Math.max(0, gravityEnergy - 1);
            if (gravityEnergy < 1) { gravity = GravityDirection.DOWN; gravityCooldown = GRAVITY_COOLDOWN_TICKS; }
        } else {
            gravityEnergy = Math.min(GRAVITY_TICKS, gravityEnergy + 0.25);
        }
    }
    public void advanceClone() {
        if (clone != null) { clone.advance(); if (!clone.active()) clone = null; }
    }
    public GravityDirection gravity() { return gravity; }
    public double gravityFraction() { return gravityEnergy / GRAVITY_TICKS; }
    public double rewindFraction() { return rewindEnergy / HISTORY_TICKS; }
    public double availableRewindFraction() { return Math.min(rewindEnergy, history.size()) / HISTORY_TICKS; }
    public int historySize() { return history.size(); }
    public int cloneCooldownTicks() { return cloneCooldown; }
    public int gravityCooldownTicks() { return gravityCooldown; }
    public PlayerSnapshot ghost() { return clone == null ? null : clone.current(); }
    public int cloneRemainingTicks() { return clone == null ? 0 : clone.remainingTicks(); }
    public boolean rewinding() { return rewinding; }
    public double oldestCameraTop(double top) { return history.oldestCameraTop(top); }
    public List<PlayerSnapshot> trail() { return history.recent(12); }
}
