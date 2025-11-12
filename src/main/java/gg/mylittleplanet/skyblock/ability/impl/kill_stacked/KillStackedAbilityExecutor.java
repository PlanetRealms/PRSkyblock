package gg.mylittleplanet.skyblock.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

public class KillStackedAbilityExecutor extends AbilityExecutor<KillStackedAbility, KillStackedAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull KillStackedAbility ability, @NotNull KillStackedAbilityExecutionContext context) {
        context.setMobsToKill(context.getMobsToKill() + ability.getAmount());
        return true;
    }

    @Override
    public int compare(@NotNull KillStackedAbilityExecutionContext context, @NotNull KillStackedAbility ability, @NotNull KillStackedAbility other) {
        return Integer.compare(ability.getAmount(), other.getAmount());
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
