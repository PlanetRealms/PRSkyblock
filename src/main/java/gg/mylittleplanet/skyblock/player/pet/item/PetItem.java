package gg.mylittleplanet.skyblock.player.pet.item;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PetItem {

    public static @NotNull ItemStack getItem(@NotNull PetImplTypeConfig config) {
        return config.item().clone()
                .builder()
                .pdcKey(PDC.ID, config.implConfig().id())
                .pdcKey(PDC.TYPE, config.typeId())
                .hideFlags()
                .build();
    }

    @Getter
    @RequiredArgsConstructor
    public enum PDC implements IPDCKey {
        ID("pet_id", DataType.STRING),
        TYPE("pet_type", DataType.STRING);

        private final String key;
        private final PersistentDataType<?, ?> type;
        private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    }
}
