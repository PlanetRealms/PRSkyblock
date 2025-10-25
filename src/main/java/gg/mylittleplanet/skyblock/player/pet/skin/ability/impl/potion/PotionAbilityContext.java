package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class PotionAbilityContext extends PetSkinAbilityContext<PotionAbility> {

    public PotionAbilityContext(@NotNull PlayerPetInstance petInstance) {
        super(PotionAbility.class, petInstance);
    }
}
