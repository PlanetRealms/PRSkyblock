package gg.mylittleplanet.skyblock.ability.impl.sell_boost;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class SellBoostAbilityExecutor extends AbilityExecutor<SellBoostAbility, SellBoostAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull SellBoostAbility ability, @NotNull SellBoostAbilityExecutionContext context) {
        final Map<ItemStack, Integer> worthMap = context.getEvent().getWorthMap();
        for (Map.Entry<ItemStack, Integer> entry : worthMap.entrySet()) {
            if (ability.getApplicableMaterials().contains(entry.getKey().getType())) {
                entry.setValue((int) (entry.getValue() * ability.getMultiplier()));
            }
        }
        return true;
    }

    @Override
    public int compare(@NotNull SellBoostAbilityExecutionContext context, @NotNull SellBoostAbility ability, @NotNull SellBoostAbility other) {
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
