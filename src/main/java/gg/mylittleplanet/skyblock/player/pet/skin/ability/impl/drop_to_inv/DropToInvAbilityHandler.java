package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class DropToInvAbilityHandler extends PetSkinAbilityHandler<DropToInvAbility, DropToInvAbilityContext> {

    @Override
    public void apply(@NotNull DropToInvAbility ability, @NotNull DropToInvAbilityContext context) {
    }

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }
}