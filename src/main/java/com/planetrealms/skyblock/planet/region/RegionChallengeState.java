package com.planetrealms.skyblock.planet.region;

import com.planetrealms.morphia.annotations.Entity;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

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

    /** Required by Morphia for challenge-state persistence. */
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

}
