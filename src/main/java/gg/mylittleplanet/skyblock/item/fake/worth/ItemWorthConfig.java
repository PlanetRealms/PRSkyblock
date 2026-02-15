package gg.mylittleplanet.skyblock.item.fake.worth;

import com.google.common.collect.Maps;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ItemWorthConfig extends ConfigPropertyClass {

    public ItemWorthConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "item/worth.yml")));
    }

    public static final ConfigProperty<Integer> DEFAULT_WORTH = new ConfigProperty<>("default-worth");
    public static final ConfigProperty<List<String>> LORE = new ConfigProperty<>("lore");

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
                        ErrorLog.unexpectedError(
                                DebugSourceImpl.ITEM_WORTH,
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

    public static final ConfigProperty<List<Material>> BLACKLIST_MATERIAL = new ConfigProperty<>("blacklist-material", config -> {
        final List<String> list = config.getStringList("blacklist-material");
        return list.stream()
                .map(Material::valueOf)
                .toList();
    });

    public static final ConfigProperty<List<NamespacedKey>> BLACKLIST_NBT = new ConfigProperty<>("blacklist-nbt", config -> {
        final List<String> list = config.getStringList("blacklist-nbt");
        return list.stream()
                .map(String::toLowerCase)
                .map(str -> {
                    final NamespacedKey key = NamespacedKey.fromString(str);
                    if (key == null)
                        ErrorLog.unexpectedError(
                                DebugSourceImpl.ITEM_WORTH,
                                "Invalid NamespacedKey in item worth blacklist-nbt: " + str
                        );

                    return key;
                })
                .filter(Objects::nonNull)
                .toList();
    });

    public static class SellGUI {
        public static final ConfigProperty<List<String>> LORE_LEFT_CLICK = new ConfigProperty<>("sell-gui.lore.left-click");
        public static final ConfigProperty<List<String>> LORE_RIGHT_CLICK = new ConfigProperty<>("sell-gui.lore.right-click");
    }

    public static int getWorth(@NotNull Material material, @Nullable ItemMeta meta) {
        final int worth = NBT_WORTH.get().entrySet().stream()
                .filter(entry -> {
                    final NamespacedKey key = entry.getKey();
                    return meta != null && meta.getPersistentDataContainer().has(key);
                })
                .findFirst()
                .map(Map.Entry::getValue)
                .orElse(-1);

        if (worth != -1)
            return worth;

        return MATERIAL_WORTH.get().getOrDefault(material, DEFAULT_WORTH.get());
    }

    public static boolean isBlacklisted(@NotNull Material type, @Nullable ItemMeta meta) {
        if (BLACKLIST_MATERIAL.get().contains(type))
            return true;

        if (meta == null)
            return false;

        for (NamespacedKey key : BLACKLIST_NBT.get()) {
            if (meta.getPersistentDataContainer().has(key))
                return true;
        }

        return false;
    }
}
