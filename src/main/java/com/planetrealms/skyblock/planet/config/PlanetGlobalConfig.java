package com.planetrealms.skyblock.planet.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;

/**
 * Global configuration for planets.
 * This configuration file contains settings that apply to all planets.
 */
public class PlanetGlobalConfig extends ConfigPropertyClass {

    public PlanetGlobalConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "planet/planet_global_config.yml")));
    }

    public static class PlanetInvite {
        public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>("planet-invite.expire-time");
        public static final ConfigProperty<Integer> MAX_INVITES_PER_SENDER = new ConfigProperty<>("planet-invite.max-invites-per-sender");
    }

    public static final ConfigProperty<String> PLANET_CREATION_MENU = new ConfigProperty<>("planet-creation-menu");
}
