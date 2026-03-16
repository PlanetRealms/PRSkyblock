package gg.mylittleplanet.skyblock.season.info;

import com.google.common.collect.Table;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import org.jetbrains.annotations.NotNull;

/**
 * This represents information about a season stored in configuration files.
 * To start a new season, info about the next one is needed.
 */
public record SeasonInfo(int seasonNumber,
                         @NotNull Table<@NotNull PlanetSkillType, @NotNull String, @NotNull Double> amplifiedSkills,
                         int maxAmplifiedPointsPerDay) {
}
