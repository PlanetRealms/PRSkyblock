package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class DoubleOreAbility extends PetSkinAbility {

    public DoubleOreAbility(float chance) {
        super(chance);
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return true;
    }
}
