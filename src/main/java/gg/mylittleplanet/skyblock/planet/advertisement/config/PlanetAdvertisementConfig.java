package gg.mylittleplanet.skyblock.planet.advertisement.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;

/**
 * Configuration for advertisement.
 * This configuration file contains settings that apply to planet advertisement.
 */
public class PlanetAdvertisementConfig extends ConfigPropertyClass {

    public PlanetAdvertisementConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "planet/advertisement.yml")));
    }

    public static final ConfigProperty<Integer> MAX_AD_SPOTS = new ConfigProperty<>("max-ad-spots");
    public static final ConfigProperty<Integer> QUICK_BID_INCREMENT = new ConfigProperty<>("quick-bid-increment");
    public static final ConfigProperty<Integer> AD_TIME = new ConfigProperty<>("ad-time");
}
