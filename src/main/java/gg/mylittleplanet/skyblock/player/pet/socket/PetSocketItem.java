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

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PetSocketItem {

    public static @NotNull ItemStack getItem(@NotNull PetSocket petSocket) {
        final var config = petSocket.config();
        final var item = config.itemBuilder()
                .builder()
                .pdcKey(PDC.ID,  config.id())
                .pdcKey(PDC.APPLIED_SHARDS, petSocket.appliedShardIds())
                .hideFlags()
                .build();
        // FIXME finish this!!
        //INSTANCE.getItemTracker().stampItem(item, pet.getTrackedItemData());
        UnstackableItem.makeUnstackable(item);
        return item;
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
