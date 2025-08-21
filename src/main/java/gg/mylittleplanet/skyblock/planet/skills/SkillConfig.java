package gg.mylittleplanet.skyblock.planet.skills;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record SkillConfig(@NotNull ConfigItemBuilder item,
                          @NotNull Map<String, SkillSubtypeConfig> subtypeConfigs) {
}
