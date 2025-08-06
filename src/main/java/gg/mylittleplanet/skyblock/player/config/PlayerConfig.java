package gg.mylittleplanet.skyblock.player.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

/**
 * Global configuration for planets.
 * This configuration file contains settings that apply to all planets.
 */
@ConfigPropertyClass
public class PlayerConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_global_config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static class Home {
        public static class GUI {
            public static final ConfigProperty<String> TITLE = new ConfigProperty<>(CONFIG_FILE, "home.gui.title");
            public static final ConfigItemBuilder HOME_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("home.gui.home-button"));
            public static final ConfigItemBuilder UNLOCKED_SLOT_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("home.gui.unlocked-slot-button"));
            public static final ConfigItemBuilder LOCKED_SLOT_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("home.gui.locked-slot-button"));
        }

        public static class ManageGUI {
            public static final ConfigProperty<String> TITLE = new ConfigProperty<>(CONFIG_FILE, "home.manage-gui.title");
            public static final ConfigItemBuilder DELETE_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("home.manage-gui.delete-button"));
            public static final ConfigProperty<Integer> DELETE_BUTTON_SLOT = new ConfigProperty<>(CONFIG_FILE, "home.manage-gui.delete-button.slot");
            public static final ConfigItemBuilder RENAME_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("home.manage-gui.rename-button"));
            public static final ConfigProperty<Integer> RENAME_BUTTON_SLOT = new ConfigProperty<>(CONFIG_FILE, "home.manage-gui.rename-button.slot");
            public static final ConfigItemBuilder PICK_ICON_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("home.manage-gui.pick-icon-button"));
            public static final ConfigProperty<Integer> PICK_ICON_BUTTON_SLOT = new ConfigProperty<>(CONFIG_FILE, "home.manage-gui.pick-icon-button.slot");
            public static final ConfigItemBuilder BACK_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("home.manage-gui.back-button"));
        }
    }
}
