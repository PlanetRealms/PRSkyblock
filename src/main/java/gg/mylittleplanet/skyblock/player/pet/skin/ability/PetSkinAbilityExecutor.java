package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkinManager;
import org.jetbrains.annotations.NotNull;

public class PetSkinAbilityExecutor {
    private final PetSkinManager petSkinManager;

    public void handle(@NotNull PlayerPetInstance petInstance) {
        // FIXME retrieve the skin items and run for each.
        //  Each overriding handler should apply it to the object using the context
        // FIXME then the events or whatever will handle it or it will be applied to the player object and used when needed
        petInstance.getPlayerPet().getSkins().values().stream()
                .forEach(selectedSkin -> {
                    final PetSkin petSkin = petSkinManager.get(selectedSkin.skinId());
                    if (petSkin == null) return;

                    petSkin.getSkinItem(selectedSkin.skinItemId()).abilities();
                });
    }
}
