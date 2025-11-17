package gg.mylittleplanet.skyblock.ability.impl.hold;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.ability.impl.hold.HoldAbilityRegistry.REGISTRY;

public class HoldAbilityExecutor extends AbilityExecutor<HoldAbility, HoldAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull HoldAbility ability, @NotNull HoldAbilityExecutionContext context) {
        final var item = context.getItemStack();
        if (item == null || !ability.getItems().contains(item.getType()))
            return false;

        final var applier = new HoldAbilityApplier(context.getPlayer(), REGISTRY, ability);
        applier.applyOnEquipAbilities(REGISTRY.getRegistryId());
        return true;
    }

    @Override
    public void unApply(@NotNull HoldAbility ability, @NotNull HoldAbilityExecutionContext context) {
        final var applier = new HoldAbilityApplier(context.getPlayer(), REGISTRY, ability);
        applier.unApplyOnEquipAbilities();
    }

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    public boolean isApplyOnEquip() {
        // technically is not applied on equip, but we need to track it being applied while held
        return true;
    }
}
