package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;

import java.io.File;
import java.util.List;

/**
 * Global configuration for planets.
 * This configuration file contains settings that apply to all planets.
 */
public class PlanetPlayerOwnableBlocksConfig extends ConfigPropertyClass {
    public static PlanetPlayerOwnableBlocksConfig INSTANCE;

    public PlanetPlayerOwnableBlocksConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "planet/player_ownable_blocks.yml")));
        INSTANCE = this;
    }

    public static final ConfigProperty<List<String>> BLOCK_LIST = new ConfigProperty<>("player-ownable-blocks");
}
