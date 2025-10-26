package gg.mylittleplanet.skyblock.item;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.item.worth.FakeItemWorthApplier;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.item.FakeItemPetSkinBonusApplier;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class FakeItemStackHandler {
    private static final Map<String, FakeItemStackApplier> ITEM_APPLIERS = new ConcurrentHashMap<>();
    private static final Map<String, FakeItemMetaApplier> META_APPLIERS = new ConcurrentHashMap<>();

    static {
        registerItemApplier("worth", new FakeItemWorthApplier()
                .andThen((mlpPlayer, itemStack) ->
                        System.out.println("Applied worth applier to item: " + itemStack)
                )
        );
        registerMetaApplier("pet_skin_ability", new FakeItemPetSkinBonusApplier()
                .andThen((mlpPlayer, itemMeta) ->
                        System.out.println("Applied pet skin ability applier to item meta: " + itemMeta)
                )
        );
    }

    public static void registerItemApplier(@NotNull String id, @NotNull FakeItemStackApplier applier) {
        ITEM_APPLIERS.put(id, applier);
    }

    public static void registerMetaApplier(@NotNull String id, @NotNull FakeItemMetaApplier applier) {
        META_APPLIERS.put(id, applier);
    }

    public static void applyFakeData(@NotNull MLPPlayer player, @NotNull ItemStack itemStack) {
        final ItemMeta meta = itemStack.getItemMeta();
        List<String> appliedList = (List<String>) PDC.INSTANCE.get(itemStack.getItemMeta());
        if (appliedList == null)
            appliedList = List.of();

        System.out.println("APPLIED LIST: " + appliedList);

        final List<String> finalAppliedList = appliedList;
        META_APPLIERS.entrySet().stream()
                .filter(entry -> !finalAppliedList.contains(entry.getKey()))
                .forEach(entry -> entry.getValue().accept(player, meta));

        itemStack.setItemMeta(meta);
        ITEM_APPLIERS.entrySet().stream()
                .filter(entry -> !finalAppliedList.contains(entry.getKey()))
                .forEach(entry -> entry.getValue().accept(player, itemStack));
    }

    @Getter
    @RequiredArgsConstructor
    public static class PDC implements IPDCKey {
        public static final PDC INSTANCE = new PDC();

        private final String key = "applied_fake_lores";
        private final PersistentDataType<?, ?> type = DataType.asList(DataType.STRING);
        private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    }
}
