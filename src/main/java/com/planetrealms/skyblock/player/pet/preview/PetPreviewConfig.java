package com.planetrealms.skyblock.player.pet.preview;

import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class PetPreviewConfig extends ConfigPropertyClass {

    public PetPreviewConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(
                new File(INSTANCE.getDataFolder(), "pet/preview.yml")
        ));
    }

    public static final ConfigProperty<String> ITEM_MODEL = new ConfigProperty<>("item-model");
    public static final ConfigProperty<Integer> VIEW_COUNT = new ConfigProperty<>("view-count");
    public static final ConfigProperty<Integer> ROTATION_INTERVAL = new ConfigProperty<>("rotation-interval");
    public static final ConfigProperty<Boolean> AUTO_ROTATE = new ConfigProperty<>("auto-rotate");
    public static final ConfigProperty<Map<String, String>> PET_MODELS = new ConfigProperty<>("pet-models", config -> {
        final ConfigurationSection section = config.getConfigurationSection("pet-models");
        if (section == null) return Map.of();

        final Map<String, String> models = new LinkedHashMap<>();
        for (String id : section.getKeys(false)) {
            final String model = section.getString(id);
            if (model != null) models.put(id, model);
        }
        return Map.copyOf(models);
    });

    public static int getViewCount() {
        return Math.max(1, VIEW_COUNT.get());
    }

    public static int getRotationInterval() {
        return Math.max(1, ROTATION_INTERVAL.get());
    }
}
