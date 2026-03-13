package gg.mylittleplanet.skyblock.player.pet.shard;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.item.UnstackableItem;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PetShardItem {

    public static @NotNull ItemStack getItem(@NotNull PetShardConfig petShardConfig) {
        final var item = petShardConfig.itemBuilder()
                .builder()
                .pdcKey(PDC.INSTANCE, petShardConfig.id())
                .hideFlags()
                .build();
        // FIXME finish this!!
        //INSTANCE.getItemTracker().stampItem(item, pet.getTrackedItemData());
        UnstackableItem.makeUnstackable(item);
        return item;
    }

    public static @Nullable PetShardConfig fromItem(@NotNull ItemStack item) {
        final var itemMeta = item.getItemMeta();
        if (itemMeta == null) return null;
        final String id = PDC.INSTANCE.getString(itemMeta);
        if (id == null) return null;

        return INSTANCE.getPetShardConfigManager().get(id);
    }

    @Getter
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public static class PDC implements IPDCKey {
        public static PDC INSTANCE = new PDC();

        private final String key = "pet_shard_id";
        private final PersistentDataType<?, ?> type = PersistentDataType.STRING;
        private final JavaPlugin instance = MLPSkyblock.INSTANCE;

    }
}
