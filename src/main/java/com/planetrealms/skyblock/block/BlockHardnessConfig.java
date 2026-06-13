package com.planetrealms.skyblock.block;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.Map;
import java.util.stream.Collectors;


public class BlockHardnessConfig extends ConfigPropertyClass {

    public BlockHardnessConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "block_hardness.yml")));
    }

    public static final ConfigProperty<Map<String, Integer>> LIST = new ConfigProperty<>("", config ->
            config.getKeys(false).stream()
                    .collect(Collectors.toMap(
                            key -> key,
                            key -> config.getInt(key)
                    ))
    );
}
