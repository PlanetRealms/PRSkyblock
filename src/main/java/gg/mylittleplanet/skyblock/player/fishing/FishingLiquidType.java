package gg.mylittleplanet.skyblock.player.fishing;

import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum FishingLiquidType {
    LAVA,
    WATER;

    public static @Nullable FishingLiquidType fromBlock(@NotNull Block block) {
        return switch (block.getType()) {
            case LAVA -> LAVA;
            case WATER -> WATER;
            default -> null;
        };
    }
}
