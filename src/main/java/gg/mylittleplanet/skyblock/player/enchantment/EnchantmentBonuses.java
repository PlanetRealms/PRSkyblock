package gg.mylittleplanet.skyblock.player.enchantment;

import gg.mylittleplanet.commons.modifier.ModifiableAmount;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class EnchantmentBonuses {
    private final Map<Enchantment, ModifiableAmount<Integer>> bonuses = new HashMap<>();

    public void setBonus(@NotNull Enchantment enchantment, @NotNull ModifiableAmount<Integer> amount) {
        bonuses.put(enchantment, amount);
    }

    public @NotNull ModifiableAmount<Integer> getBonus(@NotNull Enchantment enchantment) {
        return bonuses.computeIfAbsent(enchantment, e -> new ModifiableAmount<>(0));
    }

    public void runWithBonus(@NotNull ItemStack itemStack,
                             @NotNull Enchantment enchantment,
                             @NotNull Consumer<@NotNull ItemStack> consumer) {
        final int storedLevel = itemStack.getEnchantmentLevel(enchantment);
        final int bonusLevel = this.getBonus(enchantment).getFinalAmount();
        final int newLevel = storedLevel + bonusLevel;
        if (newLevel <= 0) {
            consumer.accept(itemStack);
            return;
        }
        itemStack.editMeta(meta ->
                meta.addEnchant(enchantment, newLevel, true)
        );
        consumer.accept(itemStack);
        if (storedLevel <= 0)
            itemStack.removeEnchantment(enchantment);
        else
            itemStack.editMeta(meta ->
                    meta.addEnchant(enchantment, storedLevel, true)
            );
    }
}
