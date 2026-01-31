package gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

public record FishingMinigamePullZone(
        double targetStart,
        double targetEnd,
        double perfectStart,
        double perfectEnd
) {
    private static final int SLIDER_SEGMENTS = 21;
    private static final int TARGET_ZONE_SEGMENTS = 7;
    private static final int PERFECT_ZONE_SEGMENTS = 3;
    private static final double ZONE_SIZE = (double) TARGET_ZONE_SEGMENTS / SLIDER_SEGMENTS;
    private static final double PERFECT_SIZE = (double) PERFECT_ZONE_SEGMENTS / SLIDER_SEGMENTS;

    public static @NotNull FishingMinigamePullZone randomize() {
        final double maxStart = 1.0 - ZONE_SIZE;
        final double targetStart = ThreadLocalRandom.current().nextDouble() * maxStart;
        final double targetEnd = targetStart + ZONE_SIZE;
        final double zoneCenter = targetStart + (ZONE_SIZE / 2.0);
        final double perfectStart = zoneCenter - (PERFECT_SIZE / 2.0);
        final double perfectEnd = zoneCenter + (PERFECT_SIZE / 2.0);
        return new FishingMinigamePullZone(targetStart, targetEnd, perfectStart, perfectEnd);
    }

    public boolean containsTarget(double position) {
        return position >= targetStart && position <= targetEnd;
    }

    public boolean containsPerfect(double position) {
        return position >= perfectStart && position <= perfectEnd;
    }

    public @NotNull FishingHitResult evaluate(double position) {
        if (this.containsPerfect(position))
            return FishingHitResult.PERFECT;
        if (this.containsTarget(position))
            return FishingHitResult.NORMAL;
        return FishingHitResult.MISS;
    }

    public int targetStartIndex() {
        return (int) (targetStart * SLIDER_SEGMENTS);
    }

    public int targetEndIndex() {
        return (int) (targetEnd * SLIDER_SEGMENTS);
    }

    public int perfectStartIndex() {
        return (int) (perfectStart * SLIDER_SEGMENTS);
    }

    public int perfectEndIndex() {
        return (int) (perfectEnd * SLIDER_SEGMENTS);
    }

    public static int sliderSegments() {
        return SLIDER_SEGMENTS;
    }
}