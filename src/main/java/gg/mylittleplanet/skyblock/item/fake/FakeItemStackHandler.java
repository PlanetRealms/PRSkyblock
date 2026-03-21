package gg.mylittleplanet.skyblock.item.fake;

import gg.mylittleplanet.skyblock.item.fake.impl.sell.FakeItemSellGUIModification;
import gg.mylittleplanet.skyblock.item.fake.impl.worth.FakeItemWorthModification;
import gg.mylittleplanet.skyblock.planet.config.level.FakeItemPlanetLevelRequirementModification;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.enchantment.bonus.FakeItemEnchantmentBonusModification;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityApplier;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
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
        registerModifications();
        // start listening to the packets
        //new FakeItemPacketHandler();
    }
    
    private void registerModifications() {
        // Register built-in modifications here
        registerModification(FakeItemWorthModification::new);
        registerModification(order -> new FakeItemSellGUIModification("sell_gui_top", order));
        registerModification(order -> new FakeItemSellGUIModification("sell_gui_bottom", order));
        registerModification(order -> new FakeItemEnchantmentBonusModification(
                "pet_enchantment_bonus",
                order,
                PetAbilityApplier.Source.PET
        ));
        registerModification(order -> new FakeItemEnchantmentBonusModification(
                "pet_skin_enchantment_bonus",
                order,
                PetAbilityApplier.Source.PET_SKIN
        ));
        registerModification(FakeItemPlanetLevelRequirementModification::new);
    }

    public static void reload() {
        MODIFICATIONS.clear();
        registerModifications();
        Bukkit.getOnlinePlayers().forEach(Player::updateInventory);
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
        for (FakeItemModification<?> mod : MODIFICATIONS.values()) {
            // Each modification checks its own blacklist/config
            if (!mod.shouldApply(player, data)) continue;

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