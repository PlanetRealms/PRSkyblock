package gg.mylittleplanet.skyblock.meteor.loot;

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
public class LuckyBlockPDC implements IPDCKey {
    public static final LuckyBlockPDC INSTANCE = new LuckyBlockPDC();

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key = "lucky_block";
    private final PersistentDataType<?, ?> type = DataType.BOOLEAN;
}
