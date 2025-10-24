package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class DropToInvAbilityContext extends PetSkinAbilityContext<DropToInvAbility> {

    public DropToInvAbilityContext(@NotNull PlayerPetInstance petInstance) {
        super(DropToInvAbility.class, petInstance);
    }
}
