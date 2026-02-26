package gg.mylittleplanet.skyblock.item.fake;

import gg.mylittleplanet.skyblock.item.fake.impl.worth.FakeItemWorthModification;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.experimental.UtilityClass;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

@UtilityClass
public class FakeItemStackHandler {

    // LinkedHashMap preserves insertion order = application order
    private static final Map<String, FakeItemModification<?>> MODIFICATIONS = new LinkedHashMap<>();

    public static void initialize() {
        // Register built-in modifications here
        registerModification(FakeItemWorthModification::new);

        // start listening to the packets
        new FakeItemPacketHandler();
    }

    private static int nextOrder = 0;

    public static void registerModification(@NotNull Function<@NotNull Integer, @NotNull FakeItemModification<?>> modification) {
        final FakeItemModification<?> modInstance = modification.apply(++nextOrder);
        MODIFICATIONS.put(modInstance.getId(), modInstance);
    }

    /**
     * Apply all registered modifications to the item.
     * Each modification checks its own config/blacklist before applying.
     */
    public static void applyFakeData(@NotNull MLPPlayer player, @NotNull FakeItemData data) {
        System.out.println("APPLY FAKE DATA: " + data.getMaterial());
        for (FakeItemModification<?> mod : MODIFICATIONS.values()) {
            // Each modification checks its own blacklist/config
            if (!mod.shouldApply(data)) continue;

            mod.apply(player, data);
        }
    }

    /**
     * Remove ALL modifications' fake data from item meta.
     * Each modification removes only its own changes.
     */
    public static void removeFakeData(@NotNull ItemMeta meta) {
        for (FakeItemModification<?> mod : MODIFICATIONS.values())
            mod.remove(meta);
    }

    /**
     * Remove a specific modification's data only.
     */
    public static void removeFakeData(@NotNull String modificationId, @NotNull ItemMeta meta) {
        final FakeItemModification<?> mod = MODIFICATIONS.get(modificationId);
        if (mod != null)
            mod.remove(meta);
    }
}