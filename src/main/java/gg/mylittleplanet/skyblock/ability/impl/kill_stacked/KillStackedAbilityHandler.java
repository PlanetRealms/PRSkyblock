package gg.mylittleplanet.skyblock.ability.impl.kill_stacked;

import gg.mylittleplanet.skyblock.ability.BaseAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class KillStackedAbilityHandler extends BaseAbilityHandler<KillStackedAbility, KillStackedAbilityContext> {

    @Override
    public void apply(@NotNull KillStackedAbility ability, @NotNull KillStackedAbilityContext context) {
        context.setMobsToKill(context.getMobsToKill() + ability.getAmount());
    }

    @Override
    public int compare(@NotNull KillStackedAbilityContext context, @NotNull KillStackedAbility ability, @NotNull KillStackedAbility other) {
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
