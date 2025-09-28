package gg.mylittleplanet.skyblock.player.pet.skin.item;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
@RequiredArgsConstructor
public enum PetSkinItemPDC implements IPDCKey {
    SKIN_ID("pet_skin_set"),
    SKIN_ITEM_ID("pet_skin_id");

    private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    private final String key;
    private final PersistentDataType<?, ?> type = DataType.STRING;
}
