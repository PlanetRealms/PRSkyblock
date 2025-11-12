package gg.mylittleplanet.skyblock.ability.impl.multi_loot;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

public class MultiLootAbilityExecutor extends AbilityExecutor<MultiLootAbility, MultiLootAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull MultiLootAbility ability, @NotNull MultiLootAbilityExecutionContext context) {
        context.setNewLootLoops(context.getNewLootLoops() + ability.getAmount());
        return true;
    }

    @Override
    public int compare(@NotNull MultiLootAbilityExecutionContext context, @NotNull MultiLootAbility ability, @NotNull MultiLootAbility other) {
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

    @Override
    public boolean isCorrectType(@NotNull MultiLootAbilityExecutionContext context, @NotNull MultiLootAbility ability) {
        return ability.getLootType() == context.getLootType();
    }
}
