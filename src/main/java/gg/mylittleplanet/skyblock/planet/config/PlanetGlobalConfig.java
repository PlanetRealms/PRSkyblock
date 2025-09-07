package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.List;

/**
 * Global configuration for planets.
 * This configuration file contains settings that apply to all planets.
 */
@ConfigPropertyClass
public class PlanetGlobalConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "planet/planet_global_config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static class PlanetInvite {
        public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>(CONFIG_FILE, "planet-invite.expire-time");
    }

    public static class Blocks {
        public static final ConfigProperty<List<String>> PLAYER_OWNABLE_BLOCKS = new ConfigProperty<>(CONFIG_FILE, "blocks.player-ownable");
    }
}
