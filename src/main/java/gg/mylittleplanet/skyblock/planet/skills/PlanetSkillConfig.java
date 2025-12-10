package gg.mylittleplanet.skyblock.planet.skills;

import com.google.common.collect.Table;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public record PlanetSkillConfig(@NotNull PlanetSkillType skillType,
                                @NotNull ConfigItemBuilder item,
                                @NotNull Map<String, PlanetSkillSubtypeConfig> subtypeConfigs) {

    /**
     * Get the amount of points for the subtype skill.
     * @param key Subtype skill
     * @return Amount of points - this can be modified from the config values by the amplified skills from the season.
     */
    public double getPointsFromSubtype(@NotNull String key) {
        if (!this.subtypeConfigs.containsKey(key)) return 0;

        final @NotNull Table<@NotNull PlanetSkillType, @NotNull String, @NotNull Double> amplifiedSkills = INSTANCE.getGlobalSeasonManager().getSeasonInfo().amplifiedSkills();
        final double multiplier = amplifiedSkills.contains(this.skillType, key) ?
                amplifiedSkills.get(this.skillType, key) :
                1.0;

        return this.subtypeConfigs.get(key).points() * multiplier;
    }
}
