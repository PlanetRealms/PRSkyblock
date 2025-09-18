package gg.mylittleplanet.skyblock.player.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;

import java.io.File;

public class PlayerConfig extends ConfigPropertyClass {
    public static PlayerConfig INSTANCE;

    public PlayerConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_global_config.yml")));
        INSTANCE = this;
    }

    public static final ConfigProperty<Integer> AFK_TIME_MILLIS = new ConfigProperty<>("afk-time-millis");
    public static final ConfigProperty<Integer> MOMENTUM_TIMEOUT_MILLIS = new ConfigProperty<>("momentum-timeout-millis");
}
