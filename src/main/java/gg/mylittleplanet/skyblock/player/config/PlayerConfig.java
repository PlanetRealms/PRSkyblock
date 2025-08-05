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
            public static final ConfigProperty<String> GUI_TITLE = new ConfigProperty<>(CONFIG_FILE, "home.gui.title");
            public static final ConfigItemBuilder HOME_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("home.gui.home-button"));
        }
    }
}
