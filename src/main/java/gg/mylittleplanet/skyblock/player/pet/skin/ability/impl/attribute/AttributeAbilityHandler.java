package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.bukkit.Bukkit;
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

        Bukkit.getLogger().severe("APPLY START");
        // System.out.println("ABILITY = " + ability);
        // System.out.println("ADD MODIFIER = " + modifier);
        // System.out.println("CONTEXT = " + context);
        attributeInstance.addModifier(modifier);
        context.getAppliedModifiers().computeIfAbsent(ability, k -> new ArrayList<>()).add(modifier);
        // System.out.println("MODIFIERS NOW = " + context.getAppliedModifiers());
        Bukkit.getLogger().severe("APPLY END");
    }

    @Override
    public void unApply(@NotNull AttributeAbility ability, @NotNull AttributeAbilityContext context) {
        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final var attributeInstance = player.getAttribute(ability.getAttribute());

        Bukkit.getLogger().severe("UNAPPLY START");
        // System.out.println("ABILITY = " + ability);
        // System.out.println("REMOVE MODIFIERS = " + context.getAppliedModifiers());
        // System.out.println("CONTEXT = " + context);
        final var appliedModifiers = context.getAppliedModifiers();
        if (!appliedModifiers.containsKey(ability)) {
            Bukkit.getLogger().severe("UNAPPLY END - no modifiers to remove");
            return;
        }

        // FIXME could be null
        if (appliedModifiers.get(ability).isEmpty()) {
            Bukkit.getLogger().severe("UNAPPLY END - empty modifiers to remove");
            return;
        }
        for (AttributeModifier modifier : appliedModifiers.get(ability)) {
            // System.out.println("REMOVE MODIFIER = " + modifier);
            attributeInstance.removeModifier(modifier);
        }
        appliedModifiers.remove(ability);
        Bukkit.getLogger().severe("UNAPPLY END");
    }

    @Override
    public int compare(@NotNull AttributeAbilityContext context, @NotNull AttributeAbility ability, @NotNull AttributeAbility other) {
        final Attribute attribute = ability.getAttribute();
        final Player player = context.getPetInstance().getPlayer().getOnlinePlayer();

        final double baseValue = player.getAttribute(attribute).getBaseValue();

        return Double.compare(this.getValue(ability, baseValue), this.getValue(other, baseValue));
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
}
