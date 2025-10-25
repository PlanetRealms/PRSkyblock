package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class MomentumTimeAbility extends PetSkinAbility {
    private final float multiplier;

    public MomentumTimeAbility(float chance,
                               float multiplier) {
        super(chance);
        this.multiplier = multiplier;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return true;
    }
}
