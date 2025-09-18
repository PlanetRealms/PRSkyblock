package gg.mylittleplanet.skyblock.world;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.Location;

import java.io.File;
import java.util.List;

public class WorldManagerConfig extends ConfigPropertyClass {
    public static WorldManagerConfig INSTANCE;

    public WorldManagerConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "world_manager.yml")));
        INSTANCE = this;
    }

    public static class MongoDB {
        public static final ConfigProperty<String> HOST = new ConfigProperty<>("mongodb.host");
        public static final ConfigProperty<Integer> PORT = new ConfigProperty<>("mongodb.port");
        public static final ConfigProperty<String> AUTH = new ConfigProperty<>("mongodb.auth");
        public static final ConfigProperty<String> DATABASE = new ConfigProperty<>("mongodb.database");
        public static final ConfigProperty<String> COLLECTION = new ConfigProperty<>("mongodb.collection");
        public static final ConfigProperty<String> USERNAME = new ConfigProperty<>("mongodb.username");
        public static final ConfigProperty<String> PASSWORD = new ConfigProperty<>("mongodb.password");
        public static final ConfigProperty<String> URI = new ConfigProperty<>("mongodb.uri");
    }

    public static final ConfigProperty<String> SPAWN_WORLD_NAME = new ConfigProperty<>("spawn-world-name");
    public static final ConfigProperty<Location> SPAWN_LOCATION = new ConfigProperty<>("spawn-location");

    public static final ConfigProperty<List<String>> TEMPLATE_WORLD_NAMES = new ConfigProperty<>("template-world-names");
}
