package com.planetrealms.skyblock.player.pet.gui;

import com.planetrealms.skyblock.player.pet.PlayerPet;
import com.planetrealms.skyblock.player.pet.skin.SelectedPetSkin;
import com.planetrealms.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
@NotNullByDefault
public class PetPreviewItem {
    private static final PreviewConfig CONFIG = loadConfig();

    public int getViewCount() {
        return Math.max(1, CONFIG.viewCount());
    }

    public int getRotationInterval() {
        return Math.max(1, CONFIG.rotationInterval());
    }

    public boolean isAutoRotate() {
        return CONFIG.autoRotate();
    }

    public @Nullable ItemStack create(PlayerPet pet, int view) {
        final String model = CONFIG.petModels().get(pet.getTypeConfig().model());
        if (model == null) return null;

        final NamespacedKey itemModel = NamespacedKey.fromString(CONFIG.itemModel());
        if (itemModel == null)
            throw new IllegalStateException("Invalid pet preview item model: " + CONFIG.itemModel());

        final List<String> layers = new ArrayList<>(6);
        layers.add(model);
        for (PetSkinSlot slot : PetSkinSlot.values()) {
            final SelectedPetSkin equipped = pet.getSkins().get(slot);
            layers.add(equipped == null
                    ? "none"
                    : CONFIG.skinItems().getOrDefault(equipped.skinId() + ":" + equipped.skinItemId(), "none"));
        }
        layers.add(String.valueOf(Math.floorMod(view, getViewCount())));

        final ItemStack item = new ItemStack(Material.PAPER);
        final ItemMeta meta = item.getItemMeta();
        meta.setItemModel(itemModel);
        final var data = meta.getCustomModelDataComponent();
        data.setStrings(layers);
        meta.setCustomModelDataComponent(data);
        item.setItemMeta(meta);
        return item;
    }

    private PreviewConfig loadConfig() {
        final File file = INSTANCE.getFileLoader().loadSingleFile(
                new File(INSTANCE.getDataFolder(), "pet/preview.json")
        );
        try (FileReader reader = new FileReader(file)) {
            return INSTANCE.getGson().fromJson(reader, PreviewConfig.class);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load pet preview config: " + file, exception);
        }
    }

    private record PreviewConfig(
            String itemModel,
            int viewCount,
            int rotationInterval,
            boolean autoRotate,
            Map<String, String> petModels,
            Map<String, String> skinItems
    ) {
    }
}
