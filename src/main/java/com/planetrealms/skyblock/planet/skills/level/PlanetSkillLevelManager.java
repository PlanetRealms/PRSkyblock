package com.planetrealms.skyblock.planet.skills.level;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import oshi.annotation.concurrent.Immutable;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@Getter
public class PlanetSkillLevelManager {
    @Immutable
    private final @NotNull Map<@NotNull Integer, @NotNull PlanetSkillLevel> levels;
    private final int firstLevel;
    private final int lastLevel;

    public PlanetSkillLevelManager(@NotNull Map<@NotNull Integer, @NotNull PlanetSkillLevel> levelsMap) {
        if (levelsMap.isEmpty())
            throw new IllegalArgumentException("Levels map cannot be empty");
        
        // Sort entries by amount ascending and collect into a LinkedHashMap, then wrap as unmodifiable
        this.levels = Collections.unmodifiableMap(
                levelsMap.entrySet().stream()
                        .sorted(Map.Entry.comparingByValue(Comparator.comparingInt(PlanetSkillLevel::amount)))
                        .collect(LinkedHashMap::new,
                                (m, e) -> m.put(e.getKey(), e.getValue()),
                                LinkedHashMap::putAll)
        );
        final var keys = this.levels.keySet();
        this.firstLevel = keys.stream().mapToInt(Integer::intValue).min().orElse(0);
        this.lastLevel = keys.stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    public @NotNull PlanetSkillLevel getFirstLevelAmount() {
        return this.get(firstLevel);
    }

    public @NotNull PlanetSkillLevel getLastLevelAmount() {
        return this.get(lastLevel);
    }

    public @NotNull PlanetSkillLevel get(final int level) {
        final PlanetSkillLevel levelData = levels.get(level);
        if (levelData == null) {
            if (level < this.getFirstLevel()) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_SKILLS_LEVEL,
                        "Level " + level + " is less than the first level. Returning first level amount."
                );
                return this.getFirstLevelAmount();
            } else if (level > this.getLastLevel()) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_SKILLS_LEVEL,
                        "Level " + level + " is greater than the last level. Returning last level amount."
                );
                return this.getLastLevelAmount();
            }
            throw new IllegalArgumentException("Level " + level + " is not a valid level.");
        }
        return levelData;
    }

    // Assumes 'levels' is sorted in ascending order of PlanetSkillLevel.amount()
    public @NotNull LevelInfo getLevel(final int amount) {
        int level = firstLevel;
        for (final var entry : levels.entrySet()) {
            if (entry.getValue().amount() > amount) {
                break;
            }
            level = entry.getKey();
        }
        return new LevelInfo(level, get(level));
    }

    public float getProgress(final int amount) {
        final LevelInfo info = getLevel(amount);
        final int currentLevel = info.level();
        final int currentAmount = info.data().amount();
        final int nextAmount = get(currentLevel + 1).amount();
        return Math.min(1.0f, (float) (amount - currentAmount) / (nextAmount - currentAmount));
    }

    public @NotNull String getProgressBar(final int amount) {
        final float progress = getProgress(amount);
        final int length = 30;
        final int filled = Math.round(length * progress);
        return "<green>|".repeat(Math.max(0, filled)) + "<red>|".repeat(Math.max(0, length - filled));
    }

    public record LevelInfo(int level, @NotNull PlanetSkillLevel data) {}
}
