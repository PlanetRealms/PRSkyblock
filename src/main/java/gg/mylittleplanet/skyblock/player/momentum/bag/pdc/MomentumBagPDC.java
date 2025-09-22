package gg.mylittleplanet.skyblock.player.momentum.bag.pdc;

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
public class MomentumBagPDC implements IPDCKey {
    public static final MomentumBagPDC INSTANCE = new MomentumBagPDC();

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key = "momentum_bag";
    private final PersistentDataType<?, ?> type = DataType.STRING;
}
