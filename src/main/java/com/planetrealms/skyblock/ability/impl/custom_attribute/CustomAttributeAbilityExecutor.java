package com.planetrealms.skyblock.ability.impl.custom_attribute;

import com.planetrealms.commons.modifier.ModifiableAmount;
import com.planetrealms.skyblock.ability.execution.AbilityExecutor;
import com.planetrealms.skyblock.player.PRPlayer;
import org.jetbrains.annotations.NotNull;

public class CustomAttributeAbilityExecutor extends AbilityExecutor<CustomAttributeAbility, CustomAttributeAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbilityExecutionContext context) {
        final PRPlayer prPlayer = context.getPlayer();
        final var attributeName = ability.getAttribute();
        final ModifiableAmount<?> amount = prPlayer.getAttributes().getValue(attributeName);
        final var operation = ability.getModifierType();
        final var abilityAmount = ability.getAmount();

        final var source = context.getSource();
        final var modifier = switch (operation) {
            case FLAT -> amount.addFlatAmount(source, abilityAmount);
            case MULTIPLICATIVE -> amount.addMultiplier(source, abilityAmount);
        };
        context.trackAppliedValue(ability, modifier);
        return true;
    }

    @Override
    public void unApply(@NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbilityExecutionContext context) {
        final var modifier = context.getAppliedValue(ability);
        if (modifier == null) return;

        final PRPlayer prPlayer = context.getPlayer();
        final var attributeName = ability.getAttribute();
        final ModifiableAmount<?> amount = prPlayer.getAttributes().getValue(attributeName);

        amount.removeModifier(modifier);
        context.unTrackAppliedValue(ability);
    }

    @Override
    public int compare(@NotNull CustomAttributeAbilityExecutionContext context, @NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbility other) {
        final String attributeName = ability.getAttribute();
        final PRPlayer player = context.getPlayer();

        final ModifiableAmount<?> amount = player.getAttributes().getValue(attributeName);
        final double baseValue = amount.getBaseAmount().doubleValue();

        final double valueA = this.getValue(ability, baseValue);
        final double valueB = this.getValue(other, baseValue);

        return Double.compare(valueB, valueA);
    }


    @Override
    public boolean isComparable() {
        return true;
    }

    private double getValue(@NotNull CustomAttributeAbility ability, double baseValue) {
        return switch (ability.getModifierType()) {
            case FLAT -> ability.getAmount().doubleValue();
            case MULTIPLICATIVE -> baseValue * ability.getAmount().doubleValue();
        };
    }

    @Override
    public boolean isApplyOnEquip() {
        return true;
    }
}
