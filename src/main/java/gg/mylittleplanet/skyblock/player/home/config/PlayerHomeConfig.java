package gg.mylittleplanet.skyblock.player.home.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@ConfigPropertyClass
public class PlayerHomeConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/home/player_home_config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<Integer> MAX_HOMES = new ConfigProperty<>(CONFIG_FILE, "max-homes");

    public static class IconPickerGUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>(CONFIG_FILE, "pick-icon-gui.title");
        public static final List<ConfigItemBuilder> ICONS = new ArrayList<>();

        static {
            for (String i : CONFIG_FILE.getConfigurationSection("pick-icon-gui.icons").getKeys(false)) {
                final ConfigurationSection icon = CONFIG_FILE.getConfigurationSection("pick-icon-gui.icons." + i);
                final ConfigItemBuilder itemBuilder = new ConfigItemBuilder(icon);
                ICONS.add(itemBuilder);
            }
        }
    }
}
