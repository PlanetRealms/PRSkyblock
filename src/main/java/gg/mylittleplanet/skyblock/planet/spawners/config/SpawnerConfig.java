package gg.mylittleplanet.skyblock.planet.spawners.config;

import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Configuration for meteors.
 * This configuration file contains settings that apply to the meteor system.
 */
public class SpawnerConfig extends ConfigPropertyClass {

    public SpawnerConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "planet/spawner_config.yml")));
    }

    public static final ConfigProperty<String> STACKED_MOB_NAME = new ConfigProperty<>("stacked-mob-name");
}
