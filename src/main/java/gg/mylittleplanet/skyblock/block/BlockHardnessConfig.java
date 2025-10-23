package gg.mylittleplanet.skyblock.block;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.Map;
import java.util.stream.Collectors;


public class BlockHardnessConfig extends ConfigPropertyClass {

    public BlockHardnessConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "block_hardness.yml")));
    }

    public static final ConfigProperty<Map<String, Integer>> LIST = new ConfigProperty<>("", config ->
            config.getKeys(false).stream()
                    .collect(Collectors.toMap(
                            key -> key,
                            key -> config.getInt(key)
                    ))
    );
}
