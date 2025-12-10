package gg.mylittleplanet.skyblock.item;

import gg.mylittleplanet.skyblock.item.worth.FakeItemWorthApplier;
import gg.mylittleplanet.skyblock.planet.config.level.FakeItemRequirementApplier;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.enchantment.bonus.FakeItemEnchantmentBonusApplier;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityApplier;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import lombok.experimental.UtilityClass;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class FakeItemStackHandler {
    private static final Map<String, FakeItemStackApplier> ITEM_APPLIERS = new ConcurrentHashMap<>();
    private static final Map<String, FakeItemMetaApplier> META_APPLIERS = new ConcurrentHashMap<>();

    static {
        registerItemApplier("worth", new FakeItemWorthApplier());
        registerItemApplier("level", new FakeItemRequirementApplier());
        registerMetaApplier("pet_ability", new FakeItemEnchantmentBonusApplier(
                PetAbilityApplier.Source.PET,
                PetConfig.Pet.AffectedItemBonusLore.HEADER,
                PetConfig.Pet.AffectedItemBonusLore.FOOTER,
                PetConfig.Pet.AffectedItemBonusLore.ENTRY
        ));
        registerMetaApplier("pet_skin_ability", new FakeItemEnchantmentBonusApplier(
                PetAbilityApplier.Source.PET_SKIN,
                PetConfig.Skin.AffectedItemBonusLore.HEADER,
                PetConfig.Skin.AffectedItemBonusLore.FOOTER,
                PetConfig.Skin.AffectedItemBonusLore.ENTRY
        ));
    }

    public static void registerItemApplier(@NotNull String id, @NotNull FakeItemStackApplier applier) {
        ITEM_APPLIERS.put(id, applier);
    }

    public static void registerMetaApplier(@NotNull String id, @NotNull FakeItemMetaApplier applier) {
        META_APPLIERS.put(id, applier);
    }

    public static void applyFakeData(@NotNull MLPPlayer player, @NotNull ItemStack itemStack) {
        final ItemMeta meta = itemStack.getItemMeta();

        META_APPLIERS.forEach((key, value) -> value.accept(player, meta));

        itemStack.setItemMeta(meta);
        ITEM_APPLIERS.forEach((key, value) -> value.accept(player, itemStack));
    }
}
