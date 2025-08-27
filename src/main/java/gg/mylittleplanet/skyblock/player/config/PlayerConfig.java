package gg.mylittleplanet.skyblock.player.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

@ConfigPropertyClass
public class PlayerConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_global_config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<Integer> AFK_TIME_MILLIS = new ConfigProperty<>(CONFIG_FILE, "afk-time-millis");
}
