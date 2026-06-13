package com.planetrealms.skyblock.player.xp.pdc;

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
public class XPBottlePDC implements IPDCKey {
    public static final XPBottlePDC INSTANCE = new XPBottlePDC();

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key = "xp_bottle";
    private final PersistentDataType<?, ?> type = DataType.INTEGER;
}
