package gg.mylittleplanet.skyblock.player.enchantment;

import gg.mylittleplanet.commons.modifier.ModifiableAmount;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class EnchantmentBonuses {
    private final Map<Enchantment, ModifiableAmount<Integer>> bonuses = new HashMap<>();

    public void setBonus(@NotNull Enchantment enchantment, @NotNull ModifiableAmount<Integer> amount) {
        bonuses.put(enchantment, amount);
    }

    public @NotNull ModifiableAmount<Integer> getBonus(@NotNull Enchantment enchantment) {
        return bonuses.computeIfAbsent(enchantment, e -> new ModifiableAmount<>(0));
    }
}
