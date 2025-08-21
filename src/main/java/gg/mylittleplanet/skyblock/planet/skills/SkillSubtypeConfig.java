package gg.mylittleplanet.skyblock.planet.skills;

import gg.mylittleplanet.skyblock.planet.skills.level.SkillLevelManager;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

public record SkillSubtypeConfig(int points,
                                 @NotNull ConfigItemBuilder item,
                                 @NotNull SkillLevelManager levelManager) {
}
