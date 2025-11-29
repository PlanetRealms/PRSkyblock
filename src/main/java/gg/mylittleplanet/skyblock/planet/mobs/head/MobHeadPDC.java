package gg.mylittleplanet.skyblock.planet.mobs.head;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.EntityType;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class MobHeadPDC implements IPDCKey {
    public static final MobHeadPDC INSTANCE = new MobHeadPDC();

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key = "custom_mob_head";
    private final PersistentDataType<?, ?> type = DataType.asEnum(EntityType.class);
}
