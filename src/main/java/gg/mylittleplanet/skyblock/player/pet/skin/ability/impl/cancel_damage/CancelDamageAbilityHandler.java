package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.cancel_damage;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class CancelDamageAbilityHandler extends PetSkinAbilityHandler<CancelDamageAbility, CancelDamageAbilityContext> {

    @Override
    public void apply(@NotNull CancelDamageAbility ability, @NotNull CancelDamageAbilityContext context) {
        context.getDamageEvent().setCancelled(true);
    }

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }

    @Override
    public boolean isCorrectType(@NotNull CancelDamageAbilityContext context, @NotNull CancelDamageAbility ability) {
        return ability.getDamageCause() == context.getDamageEvent().getCause();
    }
}