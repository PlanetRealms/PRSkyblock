package com.planetrealms.skyblock.booster.item;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.pdc.data.GsonDataType;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataType;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class BoosterItemPDC implements IPDCKey {
    public static final BoosterItemPDC INSTANCE = new BoosterItemPDC();

    private final String key = "pr_booster";
    private final PersistentDataType<?, ?> type = new GsonDataType<>(PRSkyblock.INSTANCE.getGson(), BoosterItem.class);
    private final PRSkyblock instance = PRSkyblock.INSTANCE;
}