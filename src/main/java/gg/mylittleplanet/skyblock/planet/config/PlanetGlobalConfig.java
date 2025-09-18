package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;

import java.io.File;

/**
 * Global configuration for planets.
 * This configuration file contains settings that apply to all planets.
 */
public class PlanetGlobalConfig extends ConfigPropertyClass {
    public static PlanetGlobalConfig INSTANCE = new PlanetGlobalConfig();

    public PlanetGlobalConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "planet/planet_global_config.yml")));
        INSTANCE = this;
    }

    public static class PlanetInvite {
        public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>("planet-invite.expire-time");
    }
}
