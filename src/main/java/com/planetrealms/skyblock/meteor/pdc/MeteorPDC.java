package com.planetrealms.skyblock.meteor.pdc;

import com.planetrealms.morepersistentdatatypes.DataType;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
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

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key;
    private final PersistentDataType<?, ?> type;
}
