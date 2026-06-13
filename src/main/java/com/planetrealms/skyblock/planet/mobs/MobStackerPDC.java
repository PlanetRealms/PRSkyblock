package com.planetrealms.skyblock.planet.mobs;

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
public class MobStackerPDC implements IPDCKey {
    public static final MobStackerPDC INSTANCE = new MobStackerPDC();

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key = "stacked_mob";
    private final PersistentDataType<?, ?> type = DataType.INTEGER;
}
