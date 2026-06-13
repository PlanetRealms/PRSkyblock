package com.planetrealms.skyblock.planet.skills;

import com.planetrealms.skyblock.planet.skills.level.PlanetSkillLevelManager;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

public record PlanetSkillSubtypeConfig(float points,
                                       @NotNull ConfigItemBuilder item,
                                       @NotNull PlanetSkillLevelManager levelManager) {
}
