package gg.mylittleplanet.skyblock.planet.crops;

import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

public enum PlanetCropType {
    AGEABLE,
    BAMBOO,
    VERTICAL;

    public static @NotNull PlanetCropType fromBlock(@NotNull Block block) {
        return switch (block.getType()) {
            case BAMBOO, BAMBOO_SAPLING -> BAMBOO;
            case KELP, SUGAR_CANE, CACTUS -> VERTICAL;
            default -> AGEABLE;
        };
    }
}
