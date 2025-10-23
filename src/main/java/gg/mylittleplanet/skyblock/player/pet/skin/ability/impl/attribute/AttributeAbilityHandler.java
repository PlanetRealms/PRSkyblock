package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AttributeAbilityHandler extends PetSkinAbilityHandler<AttributeAbility, AttributeAbilityContext> {

    @Override
    public void apply(@NotNull AttributeAbility ability, @NotNull AttributeAbilityContext context) {
        final String modifierName = "pet_skin_attribute_modifier_" + UUID.randomUUID();
        final NamespacedKey modifierKey = new NamespacedKey(INSTANCE, modifierName);

        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final var attributeInstance = player.getAttribute(ability.getAttribute());

        final AttributeModifier modifier = new AttributeModifier(
                modifierKey,
                ability.getAmount(),
                ability.getOperation()
        );

        attributeInstance.addModifier(modifier);
        context.getAppliedValues().computeIfAbsent(ability, k -> new ArrayList<>()).add(modifier);
    }

    @Override
    public void unApply(@NotNull AttributeAbility ability, @NotNull AttributeAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final var attributeInstance = player.getAttribute(ability.getAttribute());

        final var appliedModifiers = context.getAppliedValues();
        if (!appliedModifiers.containsKey(ability)) return;

        if (appliedModifiers.get(ability).isEmpty())
            return;

        for (AttributeModifier modifier : appliedModifiers.get(ability))
            attributeInstance.removeModifier(modifier);

        appliedModifiers.remove(ability);
    }

    @Override
    public int compare(@NotNull AttributeAbilityContext context, @NotNull AttributeAbility ability, @NotNull AttributeAbility other) {
        final Attribute attribute = ability.getAttribute();
        final Player player = context.getPetInstance().getPlayer().getOnlinePlayer();

        final double baseValue = player.getAttribute(attribute).getBaseValue();

        final double valueA = this.getValue(ability, baseValue);
        final double valueB = this.getValue(other, baseValue);

        final double chanceFactorA = ability.getChance();
        final double chanceFactorB = other.getChance();

        final double expectedA = valueA * chanceFactorA;
        final double expectedB = valueB * chanceFactorB;

        return Double.compare(expectedA, expectedB);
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
