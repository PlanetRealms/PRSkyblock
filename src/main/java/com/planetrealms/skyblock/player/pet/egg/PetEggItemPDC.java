package com.planetrealms.skyblock.player.pet.egg;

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
public class PetEggItemPDC implements IPDCKey {
    public static final PetEggItemPDC INSTANCE = new PetEggItemPDC();

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key = "pet_egg";
    private final PersistentDataType<?, ?> type = DataType.BOOLEAN;
}
