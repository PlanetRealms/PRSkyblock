package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class KillStackedAbilityContext extends PetSkinAbilityContext<KillStackedAbility> {
    private int mobsToKill;

    public KillStackedAbilityContext(@NotNull PlayerPetInstance petInstance) {
        super(petInstance);
    }
}
