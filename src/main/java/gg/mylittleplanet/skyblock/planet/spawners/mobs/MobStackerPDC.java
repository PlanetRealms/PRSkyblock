package gg.mylittleplanet.skyblock.planet.spawners.mobs;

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
public class MobStackerPDC implements IPDCKey {
    public static final MobStackerPDC INSTANCE = new MobStackerPDC();

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key = "stacked_mob";
    private final PersistentDataType<?, ?> type = DataType.INTEGER;
}
