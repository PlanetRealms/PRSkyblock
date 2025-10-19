package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class AttributeAbilityContext extends PetSkinAbilityContext<AttributeAbility> {

    public AttributeAbilityContext(@NotNull PlayerPetInstance petInstance) {
        super(AttributeAbility.class, petInstance);

    }
}
