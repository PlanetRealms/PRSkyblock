package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute;

import gg.mylittleplanet.commons.modifier.ModifiableAmount;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.PlayerAttribute;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

public class CustomAttributeAbilityHandler extends PetSkinAbilityHandler<CustomAttributeAbility, CustomAttributeAbilityContext> {

    @Override
    public void apply(@NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final var attribute = ability.getAttribute();
        final ModifiableAmount<?> amount = mlpPlayer.getAttributes().get(attribute);
        final var operation = ability.getOperation();
        final var abilityAmount = ability.getAmount();

        switch (operation) {
            case ADD_NUMBER -> amount.addAdditionalAmount(abilityAmount);
            case ADD_MULTIPLIER -> amount.addMultiplier(abilityAmount);
        }

        final var appliedModifiers = context.getAppliedValues();
        appliedModifiers.put(ability, abilityAmount);
    }

    @Override
    public void unApply(@NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbilityContext context) {
        final var appliedValue = context.getAppliedValues().get(ability);
        if (appliedValue == null) return;

        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final var attribute = ability.getAttribute();
        final var amount = mlpPlayer.getAttributes().get(attribute);

        final var operation = ability.getOperation();
        switch (operation) {
            case ADD_NUMBER -> amount.addAdditionalAmount(-appliedValue.doubleValue());
            case ADD_MULTIPLIER -> amount.removeMultiplier(appliedValue);
        }

        final var appliedModifiers = context.getAppliedValues();
        appliedModifiers.remove(ability);
    }

    @Override
    public int compare(@NotNull CustomAttributeAbilityContext context, @NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbility other) {
        final PlayerAttribute attribute = ability.getAttribute();
        final MLPPlayer player = context.getPetInstance().getPlayer();

        final double baseValue = player.getAttributes().get(attribute).getBaseAmount().doubleValue();

        final double valueA = this.getValue(ability, baseValue);
        final double valueB = this.getValue(other, baseValue);

        return Double.compare(valueB, valueA);
    }


    @Override
    public boolean isComparable() {
        return true;
    }

    private double getValue(@NotNull CustomAttributeAbility ability, double baseValue) {
        return switch (ability.getOperation()) {
            case ADD_NUMBER -> ability.getAmount().doubleValue();
            case ADD_MULTIPLIER -> baseValue * ability.getAmount().doubleValue();
        };
    }

    @Override
    public boolean isApplyOnEquip() {
        return true;
    }
}
