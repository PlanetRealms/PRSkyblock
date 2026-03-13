package gg.mylittleplanet.skyblock.player.pet.socket;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.toolkit.item.UnstackableItem;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PetSocketItem {

    public static @NotNull ItemStack getItem(@NotNull PetSocket petSocket) {
        final var config = petSocket.config();
        final var item = config.itemBuilder()
                .builder()
                .pdcKey(PDC.ID, config.id())
                .pdcKey(PDC.APPLIED_SHARDS, petSocket.appliedShardIds())
                .hideFlags()
                .build();
        // FIXME finish this!!
        //INSTANCE.getItemTracker().stampItem(item, pet.getTrackedItemData());
        UnstackableItem.makeUnstackable(item);
        return item;
    }

    public static @Nullable PetSocket fromItem(@NotNull ItemStack item) {
        final var itemMeta = item.getItemMeta();
        if (itemMeta == null) return null;
        final String id = PDC.ID.getString(itemMeta);
        if (id == null) return null;

        final PetSocketConfig config = INSTANCE.getPetSocketConfigManager().get(id);
        if (config == null) return null;

        final List<String> appliedShardIds = ((List<String>) PDC.APPLIED_SHARDS.get(itemMeta));
        if (appliedShardIds == null) return null;

        return new PetSocket(config, appliedShardIds);
    }

    @Getter
    @RequiredArgsConstructor
    public enum PDC implements IPDCKey {
        ID("pet_socket_id", DataType.STRING),
        APPLIED_SHARDS("pet_socked_applied_shards", DataType.asArrayList(PersistentDataType.STRING));

        private final String key;
        private final PersistentDataType<?, ?> type;
        private final JavaPlugin instance = INSTANCE;
    }
}
