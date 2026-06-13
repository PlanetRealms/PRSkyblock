package com.planetrealms.skyblock.player.pet.skin.item;

import com.planetrealms.morepersistentdatatypes.DataType;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.ability.Ability;
import com.planetrealms.skyblock.player.pet.skin.PetSkin;
import com.planetrealms.skyblock.player.pet.skin.slot.PetSkinSlot;
import com.planetrealms.skyblock.player.pet.skin.tier.PetSkinTier;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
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
        @NotNull List<@NotNull Ability> abilities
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

        private final JavaPlugin instance = PRSkyblock.INSTANCE;
        private final String key;
        private final PersistentDataType<?, ?> type = DataType.STRING;
    }
}
