package com.planetrealms.skyblock.planet.region;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RegionChallengeStateTest {
    @Test
    void dailyRolloverCreditsTheFirstUpdateAfterMidnight() {
        final RegionChallengeState yesterday = new RegionChallengeState().observe(200L, 500d)
                .observe(200L, 510d);
        assertEquals(10d, yesterday.earnedIn(200L, 510d));
        assertEquals(0d, yesterday.earnedIn(201L, 510d));

        final RegionChallengeState today = yesterday.observe(201L, 514d);
        assertEquals(4d, today.earnedIn(201L, 514d));
        assertEquals(510d, today.getBaseline());
        assertEquals(514d, today.getLastObserved().doubleValue());
    }

    @Test
    void completedChallengesStayCompleteOnlyForTheirPeriod() {
        final RegionChallengeState done = new RegionChallengeState().observe(200L, 100d).complete(200L);
        assertTrue(done.isCompletedIn(200L));
        assertFalse(done.isCompletedIn(201L));
        assertSame(done, done.complete(200L));
        assertEquals(200L, done.getCompletedPeriod());
    }

    @Test
    void migrationPreservesOldProgressAndPrefersCombinedState() {
        final var result = RegionChallengeState.migrate(
                Map.of("new:DAILY:0", new RegionChallengeState(15L, 16L, 30d, 35d)),
                Map.of("old:DAILY:0", 15L, "new:DAILY:0", 4L),
                Map.of("old:DAILY:0", 20d),
                Map.of("old:DAILY:0", 16L),
                Map.of("old:DAILY:0", 25d)
        );
        assertEquals(2, result.size());
        assertEquals(15L, result.get("old:DAILY:0").getCompletedPeriod());
        assertEquals(5d, result.get("old:DAILY:0").earnedIn(16L, 25d));
        assertEquals(15L, result.get("new:DAILY:0").getCompletedPeriod());
    }

    @Test
    void observationDoesNotMutateAnExistingSnapshot() {
        final RegionChallengeState previous = new RegionChallengeState().observe(300L, 20d);
        final RegionChallengeState updated = previous.observe(300L, 23d);
        assertNotSame(previous, updated);
        assertEquals(20d, previous.getLastObserved().doubleValue());
        assertEquals(23d, updated.getLastObserved().doubleValue());
        assertEquals(3d, updated.earnedIn(300L, 23d));
    }
}
