package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class DropToInvAbility extends PetSkinAbility {
    public DropToInvAbility(float chance) {
        super(chance);
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return ability instanceof DropToInvAbility;
    }
}
