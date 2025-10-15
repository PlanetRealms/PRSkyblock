package gg.mylittleplanet.skyblock.player.pet.skin.item;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import gg.mylittleplanet.skyblock.player.pet.skin.tier.PetSkinTier;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public record PetSkinItem(
        @NotNull String id,
        @NotNull PetSkinSlot slot,
        @NotNull PetSkinTier tier,
        @NotNull ConfigItemBuilder displayItem,
        @NotNull Map<@NotNull String, @NotNull ConfigItemBuilder> items,
        @NotNull List<@NotNull PetSkinAbility<?>> abilities
        ) {

    public @NotNull String getDisplayName() {
        return displayItem.getDisplay();
    }

    public @NotNull ItemStack getItemStack(@NotNull PetSkin petSkin, int amount) {
        return displayItem.builder()
                .pdcKey(PDC.SKIN_ID, petSkin.id())
                .pdcKey(PDC.SKIN_ITEM_ID, id)
                .amount(amount)
                .build();
    }

    @Getter
    @RequiredArgsConstructor
    public enum PDC implements IPDCKey {
        SKIN_ID("pet_skin_set"),
        SKIN_ITEM_ID("pet_skin_id");

        private final JavaPlugin instance = MLPSkyblock.INSTANCE;
        private final String key;
        private final PersistentDataType<?, ?> type = DataType.STRING;
    }
}
