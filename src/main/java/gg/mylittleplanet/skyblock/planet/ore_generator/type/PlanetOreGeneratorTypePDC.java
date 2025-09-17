package gg.mylittleplanet.skyblock.planet.ore_generator.type;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class PlanetOreGeneratorTypePDC implements IPDCKey {
    public static final PlanetOreGeneratorTypePDC INSTANCE = new PlanetOreGeneratorTypePDC();

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key = "ore_generator_type";
    private final PersistentDataType<?, ?> type = DataType.STRING;
}
