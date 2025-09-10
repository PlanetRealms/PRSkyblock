package gg.mylittleplanet.skyblock.planet.skills;

import gg.mylittleplanet.skyblock.planet.skills.level.PlanetSkillLevelManager;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

public record PlanetSkillSubtypeConfig(int points,
                                       @NotNull ConfigItemBuilder item,
                                       @NotNull PlanetSkillLevelManager levelManager) {
}
