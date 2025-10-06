package gg.mylittleplanet.skyblock.meteor.pdc;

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
public class MeteorPDC implements IPDCKey {
    public static final MeteorPDC INSTANCE = new MeteorPDC();

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key = "meteor_type";
    private final PersistentDataType<?, ?> type = DataType.STRING;
}
