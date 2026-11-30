package com.adventureplatformer.engine;

import com.adventureplatformer.model.PlayerSnapshot;
import java.util.List;

/** Non-physical ghost replaying an immutable copy of the recorded movement. */
public final class ShadowClone {
    private final List<PlayerSnapshot> frames;
    private int index;
    public ShadowClone(List<PlayerSnapshot> frames) {
        this.frames = List.copyOf(frames);
        if (this.frames.isEmpty()) throw new IllegalArgumentException("Empty playback");
    }
    public PlayerSnapshot current() { return active() ? frames.get(index) : null; }
    public boolean active() { return index < frames.size(); }
    public void advance() { if (active()) index++; }
    public int remainingTicks() { return Math.max(0, frames.size() - index); }
}
