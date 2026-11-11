package com.planetrealms.skyblock.player.pet.egg;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class PetEggChancePDC implements IPDCKey {
    public static final PetEggChancePDC INSTANCE = new PetEggChancePDC();

    private final JavaPlugin instance = PRSkyblock.INSTANCE;
    private final String key = "pet_egg_chance";
    private final PersistentDataType<?, ?> type = PersistentDataType.INTEGER;
}
