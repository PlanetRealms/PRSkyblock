package gg.mylittleplanet.skyblock.world;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.List;

@ConfigPropertyClass
public class WorldManagerConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "world_manager.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static class MongoDB {
        public static final ConfigProperty<String> HOST = new ConfigProperty<>(CONFIG_FILE, "mongodb.host");
        public static final ConfigProperty<Integer> PORT = new ConfigProperty<>(CONFIG_FILE, "mongodb.port");
        public static final ConfigProperty<String> AUTH = new ConfigProperty<>(CONFIG_FILE, "mongodb.auth");
        public static final ConfigProperty<String> DATABASE = new ConfigProperty<>(CONFIG_FILE, "mongodb.database");
        public static final ConfigProperty<String> COLLECTION = new ConfigProperty<>(CONFIG_FILE, "mongodb.collection");
        public static final ConfigProperty<String> USERNAME = new ConfigProperty<>(CONFIG_FILE, "mongodb.username");
        public static final ConfigProperty<String> PASSWORD = new ConfigProperty<>(CONFIG_FILE, "mongodb.password");
        public static final ConfigProperty<String> URI = new ConfigProperty<>(CONFIG_FILE, "mongodb.uri");
    }

    public static final ConfigProperty<String> SPAWN_WORLD_NAME = new ConfigProperty<>(CONFIG_FILE, "spawn-world-name");
    public static final ConfigProperty<List<String>> TEMPLATE_WORLD_NAMES = new ConfigProperty<>(CONFIG_FILE, "template-world-names");
}
