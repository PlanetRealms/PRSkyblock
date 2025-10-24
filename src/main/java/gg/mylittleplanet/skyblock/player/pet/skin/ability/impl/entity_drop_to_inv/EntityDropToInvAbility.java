package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.entity_drop_to_inv;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class EntityDropToInvAbility extends PetSkinAbility {

    public EntityDropToInvAbility(float chance) {
        super(chance);
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return ability instanceof EntityDropToInvAbility;
    }
}
