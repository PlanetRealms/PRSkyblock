package gg.mylittleplanet.skyblock.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

@ConfigPropertyClass
public class MLPMessages {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "messages.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<String> PLANET_LOAD_ERROR = new ConfigProperty<>(CONFIG_FILE, "planet-load-error");
    public static final ConfigProperty<String> PLANET_NOT_CREATED = new ConfigProperty<>(CONFIG_FILE, "planet-not-created");
    public static final ConfigProperty<String> PLANET_CREATION_SUCCESS = new ConfigProperty<>(CONFIG_FILE, "planet-creation-success");
    public static final ConfigProperty<String> PLANET_TEMPLATE_NOT_FOUND = new ConfigProperty<>(CONFIG_FILE, "planet-template-not-found");
    public static final ConfigProperty<String> PLANET_NO_COOP = new ConfigProperty<>(CONFIG_FILE, "planet-no-coop");
    public static final ConfigProperty<String> PLANET_ALREADY_EXISTS = new ConfigProperty<>(CONFIG_FILE, "planet-already-exists");
    public static final ConfigProperty<String> NOT_ON_PLANET = new ConfigProperty<>(CONFIG_FILE, "not-on-planet");
    public static final ConfigProperty<String> PLANET_WARP_SET = new ConfigProperty<>(CONFIG_FILE, "planet-warp-set");
    public static final ConfigProperty<String> PLANET_WARP_DELETED = new ConfigProperty<>(CONFIG_FILE, "planet-warp-delete");
    public static final ConfigProperty<String> PLAYER_PLANET_NOT_FOUND = new ConfigProperty<>(CONFIG_FILE, "player-planet-not-found");
    public static final ConfigProperty<String> PLANET_NO_WARP = new ConfigProperty<>(CONFIG_FILE, "planet-no-warp");

    public static final ConfigProperty<String> UNKNOWN_PLAYER = new ConfigProperty<>(CONFIG_FILE, "unknown-player");
}
