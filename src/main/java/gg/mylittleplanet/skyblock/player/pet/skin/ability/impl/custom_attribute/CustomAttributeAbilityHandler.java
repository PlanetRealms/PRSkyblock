package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute;

import gg.mylittleplanet.commons.modifier.ModifiableAmount;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.PlayerAttribute;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.player.pet.skin.ability.item.FakeItemPetSkinBonusApplier.SOURCE;

public class CustomAttributeAbilityHandler extends PetSkinAbilityHandler<CustomAttributeAbility, CustomAttributeAbilityContext> {

    @Override
    public void apply(@NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final var attribute = ability.getAttribute();
        final ModifiableAmount<?> amount = mlpPlayer.getAttributes().get(attribute);
        final var operation = ability.getOperation();
        final var abilityAmount = ability.getAmount();

        final var modifier = switch (operation) {
            case ADD_NUMBER -> amount.addFlatAmount(SOURCE, abilityAmount);
            case ADD_MULTIPLIER -> amount.addMultiplier(SOURCE, abilityAmount);
        };
        context.trackAppliedValue(ability, modifier);
    }

    @Override
    public void unApply(@NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbilityContext context) {
        final var modifier = context.getAppliedValue(ability);
        if (modifier == null) return;

        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final var attribute = ability.getAttribute();

        mlpPlayer.getAttributes().get(attribute).removeModifier(modifier);
        context.unTrackAppliedValue(ability);
    }

    @Override
    public int compare(@NotNull CustomAttributeAbilityContext context, @NotNull CustomAttributeAbility ability, @NotNull CustomAttributeAbility other) {
        final PlayerAttribute attribute = ability.getAttribute();
        final MLPPlayer player = context.getPetInstance().getPlayer();

        final double baseValue = player.getAttributes().get(attribute).getFinalAmount().doubleValue();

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
