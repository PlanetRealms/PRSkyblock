package gg.mylittleplanet.skyblock.player.pet.skin;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@RequiredArgsConstructor
public class PetSkinItemPDC implements IPDCKey {
    public static final PetSkinItemPDC INSTANCE = new PetSkinItemPDC();

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key = "pet_skin";
    private final PersistentDataType<?, ?> type = DataType.STRING;
}
