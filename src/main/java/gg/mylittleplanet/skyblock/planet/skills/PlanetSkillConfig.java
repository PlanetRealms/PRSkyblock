package gg.mylittleplanet.skyblock.planet.skills;

import com.google.common.collect.Table;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public record PlanetSkillConfig(@NotNull PlanetSkillType skillType,
                                @NotNull ConfigItemBuilder item,
                                @NotNull Map<String, PlanetSkillSubtypeConfig> subtypeConfigs) {
    private static final PointsData ZERO = new PointsData(0, 0);

    public @NotNull PointsData getPointsFromSubtype(@NotNull String key) {
        if (!this.subtypeConfigs.containsKey(key)) return ZERO;

        final @NotNull Table<@NotNull PlanetSkillType, @NotNull String, @NotNull Float> amplifiedSkills = INSTANCE.getGlobalSeasonManager().getSeasonInfo().amplifiedSkills();
        final float multiplier = amplifiedSkills.contains(this.skillType, key) ?
                amplifiedSkills.get(this.skillType, key) :
                1.0f;

        final float base = this.subtypeConfigs.get(key).points();
        final float extra = (base * multiplier) - base;

        return new PointsData(base, extra);
    }

    public record PointsData(float basePoints, float amplifiedPoints) {

    }
}
