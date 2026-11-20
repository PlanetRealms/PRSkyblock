package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetPointsRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetSkillPointsRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetSkillSubTypePointsRequirement;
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

    /**
     * Point-based daily/weekly requirements measure points newly earned in the
     * active period, rather than comparing against lifetime planet statistics.
     * Other requirement types remain ordinary calendar-gated checks.
     */
    public static boolean isIncremental(Entry entry) {
        if (entry.period() == Period.ONCE) return false;
        final var requirement = entry.requirement().requirement();
        return requirement instanceof RemotePlanetPointsRequirement
                || requirement instanceof RemotePlanetSkillPointsRequirement
                || requirement instanceof RemotePlanetSkillSubTypePointsRequirement;
    }

    public static double currentValue(Entry entry, RemotePlanetRequirementContext context) {
        if (!isIncremental(entry)) return 0;
        final Object current = entry.requirement().requirement().getCurrentValue(context);
        return current instanceof Number number ? number.doubleValue() : 0;
    }

    public static double targetValue(Entry entry) {
        final var requirement = entry.requirement().requirement();
        return switch (requirement) {
            case RemotePlanetPointsRequirement points -> points.getAmount();
            case RemotePlanetSkillPointsRequirement skill -> skill.getAmount();
            case RemotePlanetSkillSubTypePointsRequirement subtype -> subtype.getAmount();
            default -> 0;
        };
    }

    public static double earnedInPeriod(
            String regionId,
            Entry entry,
            RemotePlanetData data,
            RemotePlanetRequirementContext context
    ) {
        final String key = challengeKey(regionId, entry);
        if (data.getRegionChallengeBaselinePeriods().getOrDefault(key, Long.MIN_VALUE)
                != currentPeriod(entry.period()))
            return 0;

        return Math.max(
                0,
                currentValue(entry, context)
                        - data.getRegionChallengeBaselines().getOrDefault(key, currentValue(entry, context))
        );
    }

    public static boolean isMet(
            String regionId,
            Entry entry,
            RemotePlanetData data,
            RemotePlanetRequirementContext context
    ) {
        if (data.getRewardedRegions().contains(regionId)) return true;
        if (entry.period() != Period.ONCE
                && data.getRegionChallengeCompletions().getOrDefault(
                        challengeKey(regionId, entry),
                        Long.MIN_VALUE
                ) == currentPeriod(entry.period()))
            return true;

        if (isIncremental(entry))
            return targetValue(entry) <= 0
                    || earnedInPeriod(regionId, entry, data, context) >= targetValue(entry);

        return entry.requirement().requirement().isMet(context);
    }

    public static float progress(
            String regionId,
            Entry entry,
            RemotePlanetData data,
            RemotePlanetRequirementContext context
    ) {
        if (isMet(regionId, entry, data, context)) return 1f;
        if (isIncremental(entry)) {
            final double goal = targetValue(entry);
            return goal <= 0
                    ? 1f
                    : Math.clamp(
                            (float) (earnedInPeriod(regionId, entry, data, context) / goal),
                            0f,
                            1f
                    );
        }
        return Math.clamp(entry.requirement().requirement().getProgress(context), 0f, 1f);
    }

    /**
     * Calculate progress for just the main requirements, daily challenges or
     * weekly challenges. Unconfigured periods return 0 and are displayed as
     * "None" in the GUI.
     */
    public static float periodProgress(PlanetRegionConfig region, RemotePlanetData data, Period period) {
        final var context = new RemotePlanetRequirementContext(data);
        float sum = 0;
        int count = 0;

        for (final Entry entry : entries(region)) {
            if (entry.period() != period) continue;
            sum += progress(region.id(), entry, data, context);
            count++;
        }

        return count == 0 ? 0f : sum / count;
    }

    public static float totalProgress(PlanetRegionConfig region, RemotePlanetData data) {
        final List<Entry> entries = entries(region);
        if (entries.isEmpty()) return 0f;
        final var context = new RemotePlanetRequirementContext(data);
        float sum = 0;
        for (final Entry entry : entries)
            sum += progress(region.id(), entry, data, context);
        return sum / entries.size();
    }

    public enum CompletionStatus {
        IN_PROGRESS, MAIN_COMPLETE, COMPLETE
    }

    /**
     * Distinguish unfinished main requirements from finished main requirements
     * with pending calendar challenges, and from full completion.
     */
    public static CompletionStatus completionStatus(PlanetRegionConfig region, RemotePlanetData data) {
        if (isComplete(region, data)) return CompletionStatus.COMPLETE;
        if (areMainRequirementsComplete(region, data)) return CompletionStatus.MAIN_COMPLETE;
        return CompletionStatus.IN_PROGRESS;
    }

    private static boolean areMainRequirementsComplete(PlanetRegionConfig region, RemotePlanetData data) {
        if (region.requirements().isEmpty())
            return !region.dailyChallenges().isEmpty() || !region.weeklyChallenges().isEmpty();

        final var context = new RemotePlanetRequirementContext(data);
        for (int index = 0; index < region.requirements().size(); index++) {
            final Entry entry = new Entry(region.requirements().get(index), Period.ONCE, index);
            if (!isMet(region.id(), entry, data, context))
                return false;
        }
        return true;
    }

    public static boolean isComplete(PlanetRegionConfig region, RemotePlanetData data) {
        final List<Entry> entries = entries(region);
        // Empty regions cannot generate an unlock point without player progress.
        if (entries.isEmpty()) return false;

        final var context = new RemotePlanetRequirementContext(data);
        for (final Entry entry : entries)
            if (!isMet(region.id(), entry, data, context))
                return false;
        return true;
    }
}
