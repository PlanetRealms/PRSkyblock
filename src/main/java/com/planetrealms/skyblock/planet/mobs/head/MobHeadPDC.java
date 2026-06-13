package com.planetrealms.skyblock.planet.mobs.head;

import com.planetrealms.morepersistentdatatypes.DataType;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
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

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key = "custom_mob_head";
    private final PersistentDataType<?, ?> type = DataType.asEnum(EntityType.class);
}
