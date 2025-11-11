package gg.mylittleplanet.skyblock.ability.impl.multi_mine;

import gg.mylittleplanet.skyblock.ability.BaseAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class MultiMineAbilityHandler extends BaseAbilityHandler<MultiMineAbility, MultiMineAbilityContext> {

    @Override
    public void apply(@NotNull MultiMineAbility ability, @NotNull MultiMineAbilityContext context) {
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
