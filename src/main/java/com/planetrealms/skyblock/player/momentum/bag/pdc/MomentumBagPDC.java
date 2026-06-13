package com.planetrealms.skyblock.player.momentum.bag.pdc;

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
public class MomentumBagPDC implements IPDCKey {
    public static final MomentumBagPDC INSTANCE = new MomentumBagPDC();

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key = "momentum_bag";
    private final PersistentDataType<?, ?> type = DataType.STRING;
}
