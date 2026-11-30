package com.adventureplatformer.engine;

import com.adventureplatformer.model.PlayerSnapshot;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Bounded, chronological history. Removing the newest frame discards the future. */
public final class PlayerHistory {
    private final int capacity;
    private final Deque<PlayerSnapshot> frames = new ArrayDeque<>();
    public PlayerHistory(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
        this.capacity = capacity;
    }
    public void record(PlayerSnapshot frame) {
        if (frames.size() == capacity) frames.removeFirst();
        frames.addLast(frame);
    }
    public PlayerSnapshot pop() { return frames.pollLast(); }
    public int size() { return frames.size(); }
    public void clear() { frames.clear(); }
    public List<PlayerSnapshot> copy() { return List.copyOf(frames); }
    public List<PlayerSnapshot> recent(int count) {
        if (count < 0) throw new IllegalArgumentException("negative count");
        List<PlayerSnapshot> all = new ArrayList<>(frames);
        return List.copyOf(all.subList(Math.max(0, all.size() - count), all.size()));
    }
    public double oldestCameraTop(double currentTop) {
        return frames.isEmpty() ? currentTop : Math.max(currentTop, frames.peekFirst().cameraTop());
    }
}
