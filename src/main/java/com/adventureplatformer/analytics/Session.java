package com.adventureplatformer.analytics;

import com.adventureplatformer.model.World;
import java.util.UUID;
import java.time.Instant;

/** Immutable final attempt record; active time excludes pause and menus. */
public record Session(UUID id, Instant ended, World world, String outcome, int score,
                      long durationMs, int gems, int landings, int falls,
                      int gravitySwitches, int rewinds, int clones, int difficultyChanges) {
    public Session {
        java.util.Objects.requireNonNull(id); java.util.Objects.requireNonNull(ended);
        java.util.Objects.requireNonNull(world);
        if (!java.util.Set.of("COMPLETE", "FAILED", "ABANDONED").contains(outcome)
                || score<0 || durationMs<0 || gems<0 || landings<0 || falls<0 || gravitySwitches<0
                || rewinds<0 || clones<0 || difficultyChanges<0) throw new IllegalArgumentException("Invalid session");
    }
    public String encode() {
        return String.join("\t", id.toString(),ended.toString(),world.name(),outcome,
                ""+score,""+durationMs,""+gems,""+landings,""+falls,""+gravitySwitches,""+rewinds,""+clones,""+difficultyChanges);
    }
    public static Session decode(String line) {
        String[] a=line.split("\t",-1);
        if(a.length!=13)throw new IllegalArgumentException("Invalid session row");
        return new Session(UUID.fromString(a[0]),Instant.parse(a[1]),World.valueOf(a[2]),a[3],Integer.parseInt(a[4]),Long.parseLong(a[5]),Integer.parseInt(a[6]),Integer.parseInt(a[7]),Integer.parseInt(a[8]),Integer.parseInt(a[9]),Integer.parseInt(a[10]),Integer.parseInt(a[11]),Integer.parseInt(a[12]));
    }
}
