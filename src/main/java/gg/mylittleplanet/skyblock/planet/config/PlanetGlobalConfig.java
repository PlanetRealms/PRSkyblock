package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;

/**
 * Global configuration for planets.
 * This configuration file contains settings that apply to all planets.
 */
public class PlanetGlobalConfig extends ConfigPropertyClass {
    public static PlanetGlobalConfig INSTANCE = new PlanetGlobalConfig();

    public PlanetGlobalConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "planet/planet_global_config.yml")));
        INSTANCE = this;
    }

    public static class PlanetInvite {
        public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>("planet-invite.expire-time");
    }

    public static class PlanetChat {
        public static final ConfigProperty<String> PLANET_CHAT_FORMAT = new ConfigProperty<>("planet-chat.format");
        public static final ConfigProperty<String> PLANET_CHAT_SPY_PREFIX = new ConfigProperty<>("planet-chat.spy-prefix");
    }

    public static final ConfigProperty<String> PLANET_CREATION_MENU = new ConfigProperty<>("planet-creation-menu");
}
