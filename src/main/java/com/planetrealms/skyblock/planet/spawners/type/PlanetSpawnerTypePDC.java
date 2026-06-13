package com.planetrealms.skyblock.planet.spawners.type;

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
public class PlanetSpawnerTypePDC implements IPDCKey {
    public static final PlanetSpawnerTypePDC INSTANCE = new PlanetSpawnerTypePDC();

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key = "spawner_type";
    private final PersistentDataType<?, ?> type = DataType.STRING;
}
