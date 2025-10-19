package gg.mylittleplanet.skyblock.player.pet.skin.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerEvent;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PetSkinEvent extends MLPPlayerEvent {
    private final @NotNull PlayerPetInstance petInstance;
    private final @NotNull PetSkinItem petSkinItem;

    public PetSkinEvent(@NotNull MLPPlayer player,
                        @NotNull PlayerPetInstance petInstance,
                        @NotNull PetSkinItem petSkinItem) {
        super(player);
        this.petInstance = petInstance;
        this.petSkinItem = petSkinItem;
    }
}
