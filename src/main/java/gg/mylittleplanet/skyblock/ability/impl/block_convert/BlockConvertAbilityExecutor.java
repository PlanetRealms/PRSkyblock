package gg.mylittleplanet.skyblock.ability.impl.block_convert;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class BlockConvertAbilityExecutor extends AbilityExecutor<BlockConvertAbility, BlockConvertAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull BlockConvertAbility ability, @NotNull BlockConvertAbilityExecutionContext context) {
        for (ItemStack originalDrop : context.getOriginalDrops()) {
            final Material material = this.getBlockMaterial(originalDrop.getType());
            if (material == null) {
                context.getProcessedDrops().add(originalDrop);
                continue;
            }

            ItemStack smeltedDrop = new ItemStack(material, originalDrop.getAmount());
            context.getProcessedDrops().add(smeltedDrop);
        }
        return true;
    }

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }

    private Material getBlockMaterial(Material material) {
        return switch (material) {
            case COAL -> Material.COAL_BLOCK;
            case RAW_IRON -> Material.IRON_BLOCK;
            case RAW_COPPER -> Material.COPPER_BLOCK;
            case RAW_GOLD -> Material.GOLD_BLOCK;
            case LAPIS_LAZULI -> Material.LAPIS_BLOCK;
            case REDSTONE -> Material.REDSTONE_BLOCK;
            case DIAMOND -> Material.DIAMOND_BLOCK;
            case EMERALD -> Material.EMERALD_BLOCK;
            default -> null;
        };
    }
}