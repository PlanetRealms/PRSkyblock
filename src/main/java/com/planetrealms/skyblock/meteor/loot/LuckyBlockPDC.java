package com.planetrealms.skyblock.meteor.loot;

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
public class LuckyBlockPDC implements IPDCKey {
    public static final LuckyBlockPDC INSTANCE = new LuckyBlockPDC();

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key = "lucky_block";
    private final PersistentDataType<?, ?> type = DataType.BOOLEAN;
}
