package gg.mylittleplanet.skyblock.ability.impl.cancel_damage;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

public class CancelDamageAbilityExecutor extends AbilityExecutor<CancelDamageAbility, CancelDamageAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull CancelDamageAbility ability, @NotNull CancelDamageAbilityExecutionContext context) {
        context.getDamageEvent().setCancelled(true);
        return true;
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
    public boolean isCorrectType(@NotNull CancelDamageAbilityExecutionContext context, @NotNull CancelDamageAbility ability) {
        return ability.getDamageCause() == context.getDamageEvent().getCause();
    }
}