package gg.mylittleplanet.skyblock.planet.skills;

import com.google.common.collect.Table;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public record PlanetSkillConfig(@NotNull PlanetSkillType skillType,
                                @NotNull ConfigItemBuilder item,
                                @NotNull Map<String, PlanetSkillSubtypeConfig> subtypeConfigs) {

    public double getPointsFromSubtype(@NotNull String key) {
        if (!this.subtypeConfigs.containsKey(key)) return 0;

        final @NotNull Table<@NotNull PlanetSkillType, @NotNull String, @NotNull Double> amplifiedSkills = INSTANCE.getGlobalSeasonManager().getSeasonInfo().amplifiedSkills();
        System.out.println(amplifiedSkills);
        System.out.println("sk");
        final double multiplier = amplifiedSkills.contains(this.skillType, key) ?
                amplifiedSkills.get(this.skillType, key) :
                1.0;

        return this.subtypeConfigs.get(key).points() * multiplier;
    }
}
