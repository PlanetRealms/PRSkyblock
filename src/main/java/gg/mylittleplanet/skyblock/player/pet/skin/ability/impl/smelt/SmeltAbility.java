package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class SmeltAbility extends PetSkinAbility {
    public SmeltAbility(float chance) {
        super(chance);
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return ability instanceof SmeltAbility;
    }
}
