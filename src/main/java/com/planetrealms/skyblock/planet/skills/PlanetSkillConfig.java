package com.planetrealms.skyblock.planet.skills;

import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record PlanetSkillConfig(@NotNull PlanetSkillType skillType,
                                @NotNull ConfigItemBuilder item,
                                @NotNull Map<String, PlanetSkillSubtypeConfig> subtypeConfigs) {

    public float getPointsFromSubtype(@NotNull String key) {
        final PlanetSkillSubtypeConfig config = this.subtypeConfigs.get(key);
        return config == null ? 0.0f : config.points();
    }
}
