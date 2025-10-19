package gg.mylittleplanet.skyblock.player.pet.skin.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import org.jetbrains.annotations.NotNull;

public class PetSkinUnEquipEvent extends PetSkinEvent {

    public PetSkinUnEquipEvent(@NotNull MLPPlayer player,
                               @NotNull PlayerPetInstance petInstance,
                               @NotNull PetSkinItem petSkinItem) {
        super(player, petInstance, petSkinItem);
    }
}
