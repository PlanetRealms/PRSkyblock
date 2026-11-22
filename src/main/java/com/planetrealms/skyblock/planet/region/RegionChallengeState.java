package com.planetrealms.skyblock.planet.region;

import com.planetrealms.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Persisted calendar state for one region requirement.
 *
 * Values are replaced rather than mutated so RemotePlanetData snapshots can
 * safely share them with other servers and asynchronous readers.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@NotNullByDefault
@Entity
public final class RegionChallengeState {
    private long completedPeriod = Long.MIN_VALUE;
    private long baselinePeriod = Long.MIN_VALUE;
    private double baseline;
    private @Nullable Double lastObserved;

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
