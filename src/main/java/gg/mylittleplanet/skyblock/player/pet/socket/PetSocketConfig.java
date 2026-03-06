package gg.mylittleplanet.skyblock.player.pet.socket;

import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record PetSocketConfig(
        @NotNull String id,
        @NotNull PlanetSkillType skillType,
        @NotNull List<@NotNull String> acceptedShardIds,
        int requiredShardAmount,
        @NotNull ConfigItemBuilder itemBuilder
        ) {
}
