package com.planetrealms.skyblock.planet.spawners.config;

import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class SpawnerConfig extends ConfigPropertyClass {

    public SpawnerConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "planet/spawner_config.yml")));
    }

    public static final ConfigProperty<String> STACKED_MOB_NAME = new ConfigProperty<>("stacked-mob-name");
}
