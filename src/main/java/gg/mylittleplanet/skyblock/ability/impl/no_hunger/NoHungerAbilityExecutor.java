package gg.mylittleplanet.skyblock.ability.impl.no_hunger;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.jetbrains.annotations.NotNull;

public class NoHungerAbilityExecutor extends AbilityExecutor<NoHungerAbility, NoHungerAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull NoHungerAbility ability, @NotNull NoHungerAbilityExecutionContext context) {
        final FoodLevelChangeEvent event = context.getFoodEvent();
        event.setCancelled(true);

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
}
