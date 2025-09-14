package gg.mylittleplanet.skyblock.planet.crops;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.impl.AgeableCustomCrop;
import gg.mylittleplanet.skyblock.planet.crops.impl.BambooCustomCrop;
import gg.mylittleplanet.skyblock.planet.crops.impl.VerticalCustomCrop;
import lombok.experimental.UtilityClass;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@UtilityClass
public class CropManager {

    public static @Nullable CustomCrop fromBlock(@NotNull PlanetInstance planetInstance, @NotNull Block block) {
        return switch (block.getType()) {
            case BAMBOO, BAMBOO_SAPLING -> new BambooCustomCrop(planetInstance, block);
            case KELP, SUGAR_CANE, CACTUS -> new VerticalCustomCrop(planetInstance, block);
            default -> {
                if (block.getBlockData() instanceof Ageable ageable)
                    yield new AgeableCustomCrop(block, ageable);

                yield null;
            }
        };
    }
}
