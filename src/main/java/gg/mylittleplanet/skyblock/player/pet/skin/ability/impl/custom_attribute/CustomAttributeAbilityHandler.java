package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute;

import gg.mylittleplanet.commons.modifier.ModifiableAmount;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.player.pet.skin.ability.item.FakeItemPetSkinBonusApplier.SOURCE;

public class CustomAttributeAbilityHandler extends PetSkinAbilityHandler<CustomAttributeAbility, CustomAttributeAbilityContext> {

    @Override
    public void apply(@NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final var attributeName = ability.getAttribute();
        final ModifiableAmount<?> amount = mlpPlayer.getAttributes().getValue(attributeName);
        final var operation = ability.getModifierType();
        final var abilityAmount = ability.getAmount();

        final var modifier = switch (operation) {
            case FLAT -> amount.addFlatAmount(SOURCE, abilityAmount);
            case MULTIPLICATIVE -> amount.addMultiplier(SOURCE, abilityAmount);
        };
        context.trackAppliedValue(ability, modifier);
    }

    @Override
    public void unApply(@NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbilityContext context) {
        final var modifier = context.getAppliedValue(ability);
        if (modifier == null) return;

        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final var attributeName = ability.getAttribute();
        final ModifiableAmount<?> amount = mlpPlayer.getAttributes().getValue(attributeName);

        amount.removeModifier(modifier);
        context.unTrackAppliedValue(ability);
    }

    @Override
    public int compare(@NotNull CustomAttributeAbilityContext context, @NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbility other) {
        final String attributeName = ability.getAttribute();
        final MLPPlayer player = context.getPetInstance().getPlayer();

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
