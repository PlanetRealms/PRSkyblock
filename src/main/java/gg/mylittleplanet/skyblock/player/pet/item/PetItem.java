package gg.mylittleplanet.skyblock.player.pet.item;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.config.PetTypeConfig;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.experimental.UtilityClass;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PetItem {

    public static @NotNull ItemStack getItem(@NotNull PetTypeConfig config) {
        return config.item().clone()
                .builder()
                .pdcKey(PDC.INSTANCE, config.id())
                .hideFlags()
                .build();
    }


    @Getter
    public static class PDC implements IPDCKey {
        public static final PDC INSTANCE = new PDC();

        private final String key = "pet_item";
        private final PersistentDataType<?, ?> type = DataType.STRING;
        private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    }
}
