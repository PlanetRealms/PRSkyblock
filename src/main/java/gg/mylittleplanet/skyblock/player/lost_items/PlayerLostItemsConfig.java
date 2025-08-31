package gg.mylittleplanet.skyblock.player.lost_items;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.List;

/**
 * Configuration for chat.
 * This configuration file contains settings that apply to the chat system.
 */
@ConfigPropertyClass
public class PlayerLostItemsConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_lost_items.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<Integer> ITEM_EXPIRY_MILLIS = new ConfigProperty<>(CONFIG_FILE, "item-expiry-millis");

    public static class GUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>(CONFIG_FILE, "gui.title");
        public static final ConfigProperty<List<String>> ITEM_APPEND_LORE = new ConfigProperty<>(CONFIG_FILE, "gui.item-append-lore");
        public static final ConfigItemBuilder CLEAR_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui.clear-button"));
        public static final ConfigItemBuilder NEXT_PAGE_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui.next-page-button"));
        public static final ConfigItemBuilder PREVIOUS_PAGE_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui.previous-page-button"));
    }

}
