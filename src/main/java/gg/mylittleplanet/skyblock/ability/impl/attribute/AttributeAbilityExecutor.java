package gg.mylittleplanet.skyblock.ability.impl.attribute;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AttributeAbilityExecutor extends AbilityExecutor<AttributeAbility, AttributeAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull AttributeAbility ability, @NotNull AttributeAbilityExecutionContext context) {
        final String modifierName = "pet_skin_attribute_modifier_" + UUID.randomUUID();
        final NamespacedKey modifierKey = new NamespacedKey(INSTANCE, modifierName);

        final LivingEntity entity = context.getEntity();
        final var attributeInstance = entity.getAttribute(ability.getAttribute());

        final AttributeModifier modifier = new AttributeModifier(
                modifierKey,
                ability.getAmount(),
                ability.getOperation()
        );

        attributeInstance.addModifier(modifier);
        context.trackAppliedValue(ability, modifier);
        return true;
    }

    @Override
    public void unApply(@NotNull AttributeAbility ability, @NotNull AttributeAbilityExecutionContext context) {
        final LivingEntity entity = context.getEntity();
        final var attributeInstance = entity.getAttribute(ability.getAttribute());

        final var modifier = context.getAppliedValue(ability);

        attributeInstance.removeModifier(modifier);
        context.unTrackAppliedValue(ability);
    }

    @Override
    public int compare(@NotNull AttributeAbilityExecutionContext context, @NotNull AttributeAbility ability, @NotNull AttributeAbility other) {
        final Attribute attribute = ability.getAttribute();
        final LivingEntity entity = context.getEntity();

        final double baseValue = entity.getAttribute(attribute).getBaseValue();

        final double valueA = this.getValue(ability, baseValue);
        final double valueB = this.getValue(other, baseValue);

        return Double.compare(valueB, valueA);
    }


    @Override
    public boolean isComparable() {
        return true;
    }

    private double getValue(@NotNull AttributeAbility ability, double baseValue) {
        return switch (ability.getOperation()) {
            case ADD_NUMBER -> ability.getAmount();
            case ADD_SCALAR -> ability.getAmount() * baseValue;
            case MULTIPLY_SCALAR_1 -> ability.getAmount() * (baseValue + 1);
        };
    }

    @Override
    public boolean isApplyOnEquip() {
        return true;
    }
}
