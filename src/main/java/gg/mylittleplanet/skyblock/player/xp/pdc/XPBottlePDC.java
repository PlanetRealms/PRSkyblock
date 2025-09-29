package gg.mylittleplanet.skyblock.player.xp.pdc;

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
public class XPBottlePDC implements IPDCKey {
    public static final XPBottlePDC INSTANCE = new XPBottlePDC();

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key = "xp_bottle";
    private final PersistentDataType<?, ?> type = DataType.INTEGER;
}
