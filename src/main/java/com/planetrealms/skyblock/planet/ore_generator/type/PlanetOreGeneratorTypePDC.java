package com.planetrealms.skyblock.planet.ore_generator.type;

import com.planetrealms.morepersistentdatatypes.DataType;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class PlanetOreGeneratorTypePDC implements IPDCKey {
    public static final PlanetOreGeneratorTypePDC INSTANCE = new PlanetOreGeneratorTypePDC();

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key = "ore_generator_type";
    private final PersistentDataType<?, ?> type = DataType.STRING;
}
