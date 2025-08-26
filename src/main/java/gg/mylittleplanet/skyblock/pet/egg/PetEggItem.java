package gg.mylittleplanet.skyblock.pet.egg;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.pet.config.PetConfig;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItem;
import gg.mylittleplanet.toolkit.item.behaviour.BehaviourItemRegistry;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PetEggItem {

    public static @NotNull ItemStack getNew() {
        return BehaviourItem.builder("pet_egg", PetConfig.PET_EGG_ITEM)
                .onPlace(event -> {
                    event.setBuild(false);
                    event.getPlayer().getWorld().spawnEntity(event.getBlock().getLocation(), EntityType.ARMOR_STAND);
                })
                .create(BehaviourItemRegistry.DEFAULT)
                .getItemStack();
    }

    @Getter
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public class PDC implements IPDCKey {
        public static final PDC INSTANCE = new PDC();

        private final JavaPlugin instance = MLPSkyblock.INSTANCE;
        private final String key = "pet_egg";
        private final PersistentDataType<?, ?> type = DataType.BOOLEAN;
    }
}
