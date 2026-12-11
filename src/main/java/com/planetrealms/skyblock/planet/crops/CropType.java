package com.planetrealms.skyblock.planet.crops;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum CropType {
    AGEABLE,
    BAMBOO,
    VERTICAL,
    DIRECTIONAL;

    public static @Nullable CropType fromBlock(@NotNull Block block) {
        return fromMaterial(block.getType());
    }

    public static @Nullable CropType fromMaterial(@NotNull Material material) {
        return switch (material) {
            case WHEAT, CARROTS, POTATOES, BEETROOTS, NETHER_WART, COCOA, SWEET_BERRY_BUSH -> AGEABLE;
            case BAMBOO, BAMBOO_SAPLING -> BAMBOO;
            case KELP, SUGAR_CANE, CACTUS -> VERTICAL;
            case MELON_STEM, ATTACHED_MELON_STEM, PUMPKIN_STEM, ATTACHED_PUMPKIN_STEM -> DIRECTIONAL;
            default -> null;
        };
    }

    public boolean matches(@NotNull Block block) {
        return fromBlock(block) == this;
    }
}
