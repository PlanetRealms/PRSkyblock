package gg.mylittleplanet.skyblock.booster.item;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.pdc.data.GsonDataType;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataType;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class BoosterItemPDC implements IPDCKey {
    public static final BoosterItemPDC INSTANCE = new BoosterItemPDC();

    private final String key = "mlp_booster";
    private final PersistentDataType<?, ?> type = new GsonDataType<>(MLPSkyblock.INSTANCE.getGson(), BoosterItem.class);
    private final MLPSkyblock instance = MLPSkyblock.INSTANCE;
}