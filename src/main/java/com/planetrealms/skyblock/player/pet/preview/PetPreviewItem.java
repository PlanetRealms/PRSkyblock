package com.planetrealms.skyblock.player.pet.preview;

import com.planetrealms.skyblock.player.pet.PlayerPet;
import com.planetrealms.skyblock.player.pet.skin.SelectedPetSkin;
import com.planetrealms.skyblock.player.pet.skin.slot.PetSkinSlot;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.experimental.UtilityClass;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@UtilityClass
@NotNullByDefault
public class PetPreviewItem {

    public @Nullable ItemStack create(PlayerPet pet, int view, ConfigItemBuilder itemBuilder) {
        final String model = PetPreviewConfig.PET_MODELS.get().get(pet.getTypeConfig().model());
        if (model == null) return null;

        final String modelId = PetPreviewConfig.ITEM_MODEL.get();
        final NamespacedKey itemModel = NamespacedKey.fromString(modelId);
        if (itemModel == null)
            throw new IllegalStateException("Invalid pet preview item model: " + modelId);

        final List<String> layers = new ArrayList<>(6);
        layers.add(model);
        for (PetSkinSlot slot : PetSkinSlot.values()) {
            final SelectedPetSkin equipped = pet.getSkins().get(slot);
            layers.add(equipped == null ? "none" : equipped.skinId() + ":" + equipped.skinItemId());
        }
        layers.add(String.valueOf(Math.floorMod(view, PetPreviewConfig.getViewCount())));

        final ItemStack item = itemBuilder.build();
        final ItemMeta meta = item.getItemMeta();
        meta.setItemModel(itemModel);
        final var data = meta.getCustomModelDataComponent();
        data.setStrings(layers);
        meta.setCustomModelDataComponent(data);
        item.setItemMeta(meta);
        return item;
    }
}
