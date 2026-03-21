package gg.mylittleplanet.skyblock.player.pet.skin.socket;

import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

// FIXME these items need to be modifiable at all times!
public record PetSkinSocketConfig(
        @NotNull String id,
        @NotNull PlanetSkillType skillType,
        @NotNull List<@NotNull String> acceptedShardIds,
        int requiredShardAmount,
        @NotNull ConfigItemBuilder itemBuilder,
        /*
         * The loot table for this pet socket.
         * The chances should add up to 100, but it is not required.
         * The loot will be sorted in descending order of chance, so the first loot with a chance higher than the random number will be given out.
         */
        @NotNull List<@NotNull Loot> loot
) {

    public PetSkinSocketConfig {
        loot = loot.stream()
                .sorted((loot1, loot2) -> Float.compare(loot2.chance(), loot1.chance())) // Sort in descending order of chance
                .toList();
    }

    public record Loot(
            @NotNull String skinId,
            @NotNull String itemId,
            float chance
    ) {
    }
}
