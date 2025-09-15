package gg.mylittleplanet.skyblock.planet.spawners.type;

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
public class PlanetSpawnerTypePDC implements IPDCKey {
    public static final PlanetSpawnerTypePDC INSTANCE = new PlanetSpawnerTypePDC();

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key = "spawner_type";
    private final PersistentDataType<?, ?> type = DataType.STRING;
}
