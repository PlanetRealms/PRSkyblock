package gg.mylittleplanet.skyblock.item;

import gg.mylittleplanet.skyblock.item.worth.FakeItemSellGUIApplier;
import gg.mylittleplanet.skyblock.item.worth.FakeItemWorthApplier;
import gg.mylittleplanet.skyblock.planet.config.level.FakeItemRequirementApplier;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.enchantment.bonus.FakeItemEnchantmentBonusApplier;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityApplier;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import lombok.experimental.UtilityClass;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class FakeItemStackHandler {
    private static final Map<String, FakeItemApplier> ITEM_APPLIERS = new ConcurrentHashMap<>();

    static {
        registerApplier("worth", new FakeItemWorthApplier());
        registerApplier("pet_ability", new FakeItemEnchantmentBonusApplier(
                PetAbilityApplier.Source.PET,
                PetConfig.Pet.AffectedItemBonusLore.HEADER,
                PetConfig.Pet.AffectedItemBonusLore.FOOTER,
                PetConfig.Pet.AffectedItemBonusLore.ENTRY
        ));
        registerApplier("pet_skin_ability", new FakeItemEnchantmentBonusApplier(
                PetAbilityApplier.Source.PET_SKIN,
                PetConfig.Skin.AffectedItemBonusLore.HEADER,
                PetConfig.Skin.AffectedItemBonusLore.FOOTER,
                PetConfig.Skin.AffectedItemBonusLore.ENTRY
        ));
        registerApplier("sell_gui", new FakeItemSellGUIApplier());
        registerApplier("level", new FakeItemRequirementApplier());
    }

    public static void registerApplier(@NotNull String id, @NotNull FakeItemApplier applier) {
        ITEM_APPLIERS.put(id, applier);
    }

    public static void applyFakeData(@NotNull MLPPlayer player, @NotNull FakeItemData data) {
        ITEM_APPLIERS.forEach((key, value) -> value.accept(player, data));
    }

    public static void removeFakeData(@NotNull MLPPlayer player, @NotNull ItemMeta meta) {
        if (!meta.hasLore()) return;
        var lore = meta.getLore();
        lore.removeIf(loreLine -> loreLine.startsWith("§z"));
        if (lore.isEmpty())
            meta.setLore(null);
        else
            meta.setLore(lore);
    }
}
