package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;

@Getter
public class DoubleOreAbility extends PetSkinAbility {
    private final int amount;

    public DoubleOreAbility(float chance, int amount) {
        super(chance);
        this.amount = amount;
    }
}
