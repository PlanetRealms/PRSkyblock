package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class MomentumTimeAbilityHandler extends PetSkinAbilityHandler<MomentumTimeAbility, MomentumTimeAbilityContext> {

    @Override
    public void apply(@NotNull MomentumTimeAbility ability, @NotNull MomentumTimeAbilityContext context) {
        context.setMomentumTime((long) (context.getMomentumTime() * ability.getMultiplier()));
    }

    @Override
    public int compare(@NotNull MomentumTimeAbilityContext context, @NotNull MomentumTimeAbility ability, @NotNull MomentumTimeAbility other) {
        return Float.compare(ability.getMultiplier(), other.getMultiplier());
    }

    @Override
    public boolean isComparable() {
        return true;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }
}
