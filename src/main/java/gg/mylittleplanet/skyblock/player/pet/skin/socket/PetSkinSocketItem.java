package gg.mylittleplanet.skyblock.player.pet.skin.socket;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.item.db.TrackedItemData;
import gg.mylittleplanet.toolkit.item.UnstackableItem;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PetSkinSocketItem {

    public static @NotNull ItemStack getItem(@NotNull PetSkinSocket petSkinSocket) {
        final var config = petSkinSocket.getConfig();
        final var item = config.itemBuilder()
                .addTagResolvers(
                        Placeholder.parsed("inserted_amount", petSkinSocket.getAppliedShardIds().size() + ""),
                        Placeholder.parsed("required_amount", petSkinSocket.getConfig().requiredShardAmount() + "")
                )
                .builder()
                .pdcKey(PDC.ID, config.id())
                .pdcKey(PDC.APPLIED_SHARDS, petSkinSocket.getAppliedShardIds())
                .hideFlags()
                .build();
        INSTANCE.getItemTracker().stampItem(item, petSkinSocket.getTrackedItemData());
        UnstackableItem.makeUnstackable(item);
        return item;
    }

    public static @Nullable PetSkinSocket fromItem(@NotNull ItemStack item) {
        final var itemMeta = item.getItemMeta();
        if (itemMeta == null) return null;
        final String id = PDC.ID.getString(itemMeta);
        if (id == null) return null;

        final PetSkinSocketConfig config = INSTANCE.getPetSkinSocketConfigManager().get(id);
        if (config == null) return null;

        final List<String> appliedShardIds = ((List<String>) PDC.APPLIED_SHARDS.get(itemMeta));
        if (appliedShardIds == null) return null;

        final TrackedItemData trackedItemData = INSTANCE.getItemTracker().readTrackedItemData(item);
        if (trackedItemData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PET_SOCKET,
                    "Failed to read tracked item data from pet item. ItemStack: %s".formatted(item)
            );
            return null;
        }

        return new PetSkinSocket(config, appliedShardIds, trackedItemData);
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
