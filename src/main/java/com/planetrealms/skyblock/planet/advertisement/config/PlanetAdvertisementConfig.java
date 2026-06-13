package com.planetrealms.skyblock.planet.advertisement.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;

/**
 * Configuration for advertisement.
 * This configuration file contains settings that apply to planet advertisement.
 */
public class PlanetAdvertisementConfig extends ConfigPropertyClass {

    public PlanetAdvertisementConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "planet/advertisement.yml")));
    }

    public static final ConfigProperty<Integer> MAX_AD_SPOTS = new ConfigProperty<>("max-ad-spots");
    public static final ConfigProperty<Integer> QUICK_BID_INCREMENT = new ConfigProperty<>("quick-bid-increment");
    public static final ConfigProperty<Integer> AD_TIME = new ConfigProperty<>("ad-time");
}
