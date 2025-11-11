package gg.mylittleplanet.skyblock.ability.impl.multi_mine;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

public class MultiMineAbilityExecutor extends AbilityExecutor<MultiMineAbility, MultiMineAbilityExecutionContext> {

    @Override
    public void apply(@NotNull MultiMineAbility ability, @NotNull MultiMineAbilityExecutionContext context) {
        if (!ability.isViableBlock(context.getEvent().getBlock())) return;

        context.setTimesBroken(ability.getAmount());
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
