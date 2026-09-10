package com.planetrealms.skyblock.item.worth;

import com.google.common.collect.Maps;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Map;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class ItemWorthConfig extends ConfigPropertyClass {

    public ItemWorthConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "item/worth.yml")));
    }

    public static final ConfigProperty<Integer> DEFAULT_WORTH = new ConfigProperty<>("default-worth");
    public static final ConfigProperty<Map<Material, Integer>> MATERIAL_WORTH = new ConfigProperty<>("material-worth", config -> {
        final ConfigurationSection section = config.getConfigurationSection("material-worth");
        if (section == null)
            throw new IllegalStateException("No material worth configured");

        return section.getKeys(false).stream()
                .collect(Collectors.toMap(
                        Material::valueOf,
                        section::getInt
                ));
    });
    public static final ConfigProperty<Map<NamespacedKey, Integer>> NBT_WORTH = new ConfigProperty<>("nbt-worth", config -> {
        final ConfigurationSection section = config.getConfigurationSection("nbt-worth");
        if (section == null)
            throw new IllegalStateException("No nbt worth configured");

        return section.getKeys(false).stream()
                .map(String::toLowerCase)
                .map(str -> {
                    final NamespacedKey key = NamespacedKey.fromString(str);
                    if (key == null)
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.CONFIG,
                                "Invalid NamespacedKey in item worth nbt-worth: " + str
                        );

                    return Maps.immutableEntry(key, section.getInt(str));
                })
                .filter(entry -> entry.getKey() != null)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    });

    /**
     * Gets the worth of an item based on its material and NBT data.
     *
     * @param material The material of the item.
     * @param meta     The item meta containing potential NBT data.
     * @return The worth of the item or 0 if it has no worth.
     */
    public static int getWorth(@NotNull Material material, @Nullable ItemMeta meta) {
        return NBT_WORTH.get().entrySet().stream()
                .filter(entry -> {
                    final NamespacedKey key = entry.getKey();
                    return meta != null && meta.getPersistentDataContainer().has(key);
                })
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(MATERIAL_WORTH.get().getOrDefault(material, DEFAULT_WORTH.get()));
    }
}
