package gg.mylittleplanet.skyblock.meteor.pdc;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@RequiredArgsConstructor
public enum MeteorPDC implements IPDCKey {
    TYPE("meteor_type", PersistentDataType.STRING),
    ID("meteor-id", DataType.UUID),
    ORIGIN("meteor-origin", PersistentDataType.BOOLEAN);

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key;
    private final PersistentDataType<?, ?> type;
}
