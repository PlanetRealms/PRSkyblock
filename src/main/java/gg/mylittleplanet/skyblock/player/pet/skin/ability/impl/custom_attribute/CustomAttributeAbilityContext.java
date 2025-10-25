package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class CustomAttributeAbilityContext extends PetSkinAbilityContext<CustomAttributeAbility> {

    public CustomAttributeAbilityContext(@NotNull PlayerPetInstance petInstance) {
        super(CustomAttributeAbility.class, petInstance);
    }
}
