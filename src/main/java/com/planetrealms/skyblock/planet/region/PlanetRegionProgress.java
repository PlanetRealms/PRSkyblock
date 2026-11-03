package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNullByDefault;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * A region awards one unlock point when all its requirements are complete.
 * Daily and weekly challenges retain completion only within their UTC calendar window.
 * Unlock points and challenge state belong to the planet, not individual members.
 */
@UtilityClass
@NotNullByDefault
public class PlanetRegionProgress {

    public enum Period {
        ONCE, DAILY, WEEKLY
    }

    public record Entry(PlanetRegionRequirement requirement, Period period, int index) {
    }

    public static List<Entry> entries(PlanetRegionConfig region) {
        final List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < region.requirements().size(); i++)
            entries.add(new Entry(region.requirements().get(i), Period.ONCE, i));
        for (int i = 0; i < region.dailyChallenges().size(); i++)
            entries.add(new Entry(region.dailyChallenges().get(i), Period.DAILY, i));
        for (int i = 0; i < region.weeklyChallenges().size(); i++)
            entries.add(new Entry(region.weeklyChallenges().get(i), Period.WEEKLY, i));
        return List.copyOf(entries);
    }

    public static String challengeKey(String regionId, Entry entry) {
        return regionId + ":" + entry.period().name() + ":" + entry.index();
    }

    public static long currentPeriod(Period period) {
        final LocalDate today = LocalDate.now(ZoneOffset.UTC);
        return switch (period) {
            case ONCE -> 0;
            case DAILY -> today.toEpochDay();
            case WEEKLY -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toEpochDay();
        };
    }

    public static boolean isMet(String regionId, Entry entry,
                                RemotePlanetData data, RemotePlanetRequirementContext context) {
        if (entry.period() != Period.ONCE
                && data.getRegionChallengeCompletions().getOrDefault(
                        challengeKey(regionId, entry), Long.MIN_VALUE
                ) == currentPeriod(entry.period()))
            return true;

        return entry.requirement().requirement().isMet(context);
    }

    public static float progress(String regionId, Entry entry,
                                 RemotePlanetData data, RemotePlanetRequirementContext context) {
        if (isMet(regionId, entry, data, context)) return 1f;
        return Math.clamp(entry.requirement().requirement().getProgress(context), 0f, 1f);
    }

    public static float totalProgress(PlanetRegionConfig region, RemotePlanetData data) {
        final List<Entry> entries = entries(region);
        if (entries.isEmpty()) return 1f;
        final var context = new RemotePlanetRequirementContext(data);
        float sum = 0;
        for (final Entry entry : entries)
            sum += progress(region.id(), entry, data, context);
        return sum / entries.size();
    }

    public static boolean isComplete(PlanetRegionConfig region, RemotePlanetData data) {
        final var context = new RemotePlanetRequirementContext(data);
        for (final Entry entry : entries(region))
            if (!isMet(region.id(), entry, data, context))
                return false;
        return true;
    }
}
