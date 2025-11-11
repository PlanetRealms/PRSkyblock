package gg.mylittleplanet.skyblock.player.enchantment.bonus;

import gg.mylittleplanet.commons.modifier.ModifiableAmount;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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

    public @Nullable AppliedEnchantmentBonus runWithBonus(@NotNull ItemStack itemStack,
                                                          @NotNull Enchantment enchantment) {
        final int bonusLevel = this.getBonus(enchantment).getFinalAmount();
        if (bonusLevel == 0) return null;

        final int storedLevel = itemStack.getEnchantmentLevel(enchantment);
        final int newLevel = storedLevel + bonusLevel;

        if (newLevel <= 0)
            itemStack.removeEnchantment(enchantment);
        else
            itemStack.editMeta(meta ->
                    meta.addEnchant(enchantment, newLevel, true)
            );

        return new AppliedEnchantmentBonus(itemStack, enchantment, bonusLevel);
    }


    public record AppliedEnchantmentBonus(@NotNull ItemStack itemStack,
                                          @NotNull Enchantment enchantment,
                                          int bonusLevel) {
        public void remove() {
            final int currentLevel = itemStack.getEnchantmentLevel(enchantment);
            final int newLevel = currentLevel - bonusLevel;
            if (newLevel <= 0) {
                itemStack.removeEnchantment(enchantment);
            } else {
                itemStack.editMeta(meta ->
                        meta.addEnchant(enchantment, newLevel, true)
                );
            }
        }
    }
}
