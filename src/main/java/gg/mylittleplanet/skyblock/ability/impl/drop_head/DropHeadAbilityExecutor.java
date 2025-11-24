package gg.mylittleplanet.skyblock.ability.impl.drop_head;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class DropHeadAbilityExecutor extends AbilityExecutor<DropHeadAbility, DropHeadAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull DropHeadAbility ability, @NotNull DropHeadAbilityExecutionContext context) {
        final @NotNull Entity entity = context.getEntity();
        final Material material = this.getMaterialFromEntity(entity);
        if (material == null) return false;

        final ItemStack itemStack = new ItemStack(material);
        entity.getWorld().dropItem(entity.getLocation(), itemStack);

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

    // FIXME If we want this to work with all mobs, we'll need to decide which head plugin to use so we can add compatibility
    private Material getMaterialFromEntity(@NotNull Entity entity) {
        return switch (entity.getType()) {
            case ZOMBIE -> Material.ZOMBIE_HEAD;
            case SKELETON -> Material.SKELETON_SKULL;
            case WITHER_SKELETON -> Material.WITHER_SKELETON_SKULL;
            case CREEPER -> Material.CREEPER_HEAD;
            case PIGLIN -> Material.PIGLIN_HEAD;
            default -> null;
        };
    }
}
