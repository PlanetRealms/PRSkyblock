package com.planetrealms.skyblock.player.attribute;

import com.planetrealms.commons.modifier.ModifiableAmount;
import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.player.enchantment.bonus.EnchantmentBonuses;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

@Entity
@Getter
@NoArgsConstructor
public class PlayerAttributes {
    private final @NotNull PlayerAttribute<ModifiableAmount<Double>> fishTimeMultiplier = new PlayerAttribute<>(new ModifiableAmount<>(1.0));
    private final @NotNull PlayerAttribute<ModifiableAmount<Double>> cropTimeBonus = new PlayerAttribute<>(new ModifiableAmount<>(0.0));
    private final @NotNull PlayerAttribute<ModifiableAmount<Double>> momentumTimeMultiplier = new PlayerAttribute<>(new ModifiableAmount<>(1.0));
    private final @NotNull PlayerAttribute<EnchantmentBonuses> enchantmentBonus = new PlayerAttribute<>(new EnchantmentBonuses());
    private final @NotNull PlayerAttribute<ModifiableAmount<Double>> generatorTimeMultiplier = new PlayerAttribute<>(new ModifiableAmount<>(1.0));
    private final @NotNull PlayerAttribute<ModifiableAmount<Double>> petEggSlotsBonus = new PlayerAttribute<>(new ModifiableAmount<>(0.0));

    public @NotNull PlayerAttribute<?> get(final @NotNull String attribute) {
        return switch (attribute.toLowerCase()) {
            case "fish_time_multiplier" -> fishTimeMultiplier;
            case "crop_time_bonus" -> cropTimeBonus;
            case "momentum_time_multiplier" -> momentumTimeMultiplier;
            case "enchantment_bonus" -> enchantmentBonus;
            case "generator_time_multiplier" -> generatorTimeMultiplier;
            case "pet_egg_slots_bonus" -> petEggSlotsBonus;
            default -> throw new IllegalArgumentException("Invalid attribute name: " + attribute);
        };
    }

    public @NotNull ModifiableAmount<?> getValue(final @NotNull String attribute) {
        final String lowerAttr = attribute.toLowerCase();

        if (lowerAttr.startsWith("enchantment_bonus:")) {
            final String enchantmentName = attribute.substring("enchantment_bonus:".length());
            final PlayerAttribute<?> attr = this.get("enchantment_bonus");
            final var enchantmentBonuses = (EnchantmentBonuses) attr.getValue();
            final var enchantment = RegistryAccess.registryAccess()
                    .getRegistry(RegistryKey.ENCHANTMENT)
                    .get(NamespacedKey.minecraft(enchantmentName));
            if (enchantment == null)
                throw new IllegalArgumentException("Invalid enchantment name: " + enchantmentName);
            return enchantmentBonuses.getBonus(enchantment);
        }

        final PlayerAttribute<?> attr = this.get(lowerAttr);
        return (ModifiableAmount<?>) attr.getValue();
    }
}
