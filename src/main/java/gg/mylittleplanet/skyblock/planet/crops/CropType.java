package gg.mylittleplanet.skyblock.planet.crops;

import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

public enum CropType {
    AGEABLE,
    BAMBOO,
    VERTICAL,
    DIRECTIONAL;

    public static @NotNull CropType fromBlock(@NotNull Block block) {
        return switch (block.getType()) {
            case BAMBOO, BAMBOO_SAPLING -> BAMBOO;
            case KELP, SUGAR_CANE, CACTUS -> VERTICAL;
            case MELON_STEM, PUMPKIN_STEM -> DIRECTIONAL;
            default -> AGEABLE;
        };
    }
}
