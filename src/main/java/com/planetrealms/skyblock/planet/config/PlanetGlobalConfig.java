package com.planetrealms.skyblock.planet.config;

import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Global configuration for planets.
 * This configuration file contains settings that apply to all planets.
 */
public class PlanetGlobalConfig extends ConfigPropertyClass {

    public PlanetGlobalConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "planet/planet_global_config.yml")));
    }

    public static class PlanetInvite {
        public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>("planet-invite.expire-time");
        public static final ConfigProperty<Integer> MAX_INVITES_PER_SENDER = new ConfigProperty<>("planet-invite.max-invites-per-sender");
    }

    public static class LobbyEndPortal {
        public static final ConfigProperty<Boolean> ENABLED = new ConfigProperty<>("lobby-end-portal.enabled");
        public static final ConfigProperty<Boolean> AUTO_CREATE = new ConfigProperty<>("lobby-end-portal.auto-create");
        public static final ConfigProperty<String> TEMPLATE = new ConfigProperty<>("lobby-end-portal.template");
    }

    public static final ConfigProperty<String> PLANET_CREATION_MENU = new ConfigProperty<>("planet-creation-menu");
}
