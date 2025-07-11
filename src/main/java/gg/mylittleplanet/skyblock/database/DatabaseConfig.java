package gg.mylittleplanet.skyblock.database;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

@ConfigPropertyClass
public class DatabaseConfig {
    public static File CONFIG_FILE;
    public static final YamlConfiguration CONFIG;

    static {
        CONFIG_FILE = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "database.yml"));
        CONFIG = YamlConfiguration.loadConfiguration(CONFIG_FILE);
    }

    public static class MongoDB {
        public static final ConfigProperty<String> HOST = new ConfigProperty<>(CONFIG, "mongodb.host");
        public static final ConfigProperty<Integer> PORT = new ConfigProperty<>(CONFIG, "mongodb.port");
        public static final ConfigProperty<String> AUTH = new ConfigProperty<>(CONFIG, "mongodb.auth");
        public static final ConfigProperty<String> USERNAME = new ConfigProperty<>(CONFIG, "mongodb.username");
        public static final ConfigProperty<String> PASSWORD = new ConfigProperty<>(CONFIG, "mongodb.password");
        public static final ConfigProperty<String> URI = new ConfigProperty<>(CONFIG, "mongodb.uri");
    }
}
