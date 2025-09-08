package gg.mylittleplanet.skyblock.planet.crops;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.impl.AgeableCustomCrop;
import gg.mylittleplanet.skyblock.planet.crops.impl.VerticalCustomCrop;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CropManager {

    public static @Nullable CustomCrop fromBlock(@NotNull PlanetInstance planetInstance, @NotNull Block block) {
        return switch (block.getType()) {
            case KELP, BAMBOO, SUGAR_CANE, CACTUS -> new VerticalCustomCrop(planetInstance, block);
            default -> {
                if (block.getBlockData() instanceof Ageable ageable)
                    yield new AgeableCustomCrop(block, ageable);

                yield null;
            }
        };
    }
}
