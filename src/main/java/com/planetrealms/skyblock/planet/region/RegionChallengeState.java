package com.planetrealms.skyblock.planet.region;

import com.planetrealms.morphia.annotations.Entity;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Persisted calendar state for one region requirement. All values belonging to
 * a challenge stay together instead of living in four unrelated maps.
 *
 * Values are replaced rather than mutated so RemotePlanetData snapshots can
 * safely share them with other servers and asynchronous readers.
 */
@Getter
@Entity
public final class RegionChallengeState {
    private long completedPeriod = Long.MIN_VALUE;
    private long baselinePeriod = Long.MIN_VALUE;
    private double baseline;
    private @Nullable Double lastObserved;

    /** Required by Morphia when loading existing planet documents. */
    public RegionChallengeState() {
    }

    public RegionChallengeState(
            long completedPeriod, long baselinePeriod, double baseline, @Nullable Double lastObserved
    ) {
        this.completedPeriod = completedPeriod;
        this.baselinePeriod = baselinePeriod;
        this.baseline = baseline;
        this.lastObserved = lastObserved;
    }

    /**
     * Observe a cumulative statistic. The first observation in a new UTC
     * period uses the PREVIOUS sample as its baseline, so progress made by
     * the first stat update after midnight is not lost.
     */
    public RegionChallengeState observe(long period, double current) {
        if (this.baselinePeriod != period)
            return new RegionChallengeState(
                    this.completedPeriod, period,
                    this.lastObserved == null ? current : this.lastObserved, current
            );

        if (this.lastObserved != null && Double.compare(this.lastObserved, current) == 0)
            return this;
        return new RegionChallengeState(this.completedPeriod, this.baselinePeriod, this.baseline, current);
    }

    public boolean isCompletedIn(long period) {
        return this.completedPeriod == period;
    }

    public RegionChallengeState complete(long period) {
        if (this.completedPeriod == period) return this;
        return new RegionChallengeState(period, this.baselinePeriod, this.baseline, this.lastObserved);
    }

    public double earnedIn(long period, double current) {
        return this.baselinePeriod == period ? Math.max(0d, current - this.baseline) : 0d;
    }

    /**
     * Migrate the field names used by the first iteration of region progression.
     * Existing combined states win over legacy values if both are present.
     */
    public static Map<String, RegionChallengeState> migrate(
            @Nullable Map<String, RegionChallengeState> combined,
            @Nullable Map<String, Long> completions,
            @Nullable Map<String, Double> baselines,
            @Nullable Map<String, Long> baselinePeriods,
            @Nullable Map<String, Double> lastValues
    ) {
        final Map<String, RegionChallengeState> result =
                combined == null ? new HashMap<>() : new HashMap<>(combined);
        final Set<String> keys = new HashSet<>();
        if (completions != null) keys.addAll(completions.keySet());
        if (baselines != null) keys.addAll(baselines.keySet());
        if (baselinePeriods != null) keys.addAll(baselinePeriods.keySet());
        if (lastValues != null) keys.addAll(lastValues.keySet());

        for (final String key : keys) {
            result.putIfAbsent(key, new RegionChallengeState(
                    completions == null ? Long.MIN_VALUE : completions.getOrDefault(key, Long.MIN_VALUE),
                    baselinePeriods == null ? Long.MIN_VALUE : baselinePeriods.getOrDefault(key, Long.MIN_VALUE),
                    baselines == null ? 0d : baselines.getOrDefault(key, 0d),
                    lastValues == null ? null : lastValues.get(key)
            ));
        }
        return result;
    }
}
