package gg.mylittleplanet.skyblock.ability.impl.drop_head;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import gg.mylittleplanet.skyblock.planet.mobs.head.MobHeadConfig;
import gg.mylittleplanet.skyblock.planet.mobs.head.MobHeadPDC;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.utils.EnumUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DropHeadAbilityExecutor extends AbilityExecutor<DropHeadAbility, DropHeadAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull DropHeadAbility ability, @NotNull DropHeadAbilityExecutionContext context) {
        final @NotNull Entity entity = context.getEntity();
        final EntityType entityType = entity.getType();
        final @Nullable ItemStack itemStack = this.fromEntity(entity);
        if (itemStack == null) return false;

        final ItemStack modified = new ItemBuilder(itemStack)
                .pdcKey(MobHeadPDC.INSTANCE, entityType)
                .displayName(ColorUtils.color(
                        MobHeadConfig.MOB_HEAD_NAME.get(),
                        Placeholder.parsed("entity", EnumUtils.getFancyName(entityType))))
                .build();

        entity.getWorld().dropItem(entity.getLocation(), modified);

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

    private @Nullable ItemStack fromEntity(@NotNull Entity entity) {
        final EntityType entityType = entity.getType();
        return switch (entityType) {
            case ZOMBIE -> new ItemStack(Material.ZOMBIE_HEAD);
            case SKELETON -> new ItemStack(Material.SKELETON_SKULL);
            case WITHER_SKELETON -> new ItemStack(Material.WITHER_SKELETON_SKULL);
            case CREEPER -> new ItemStack(Material.CREEPER_HEAD);
            case PIGLIN -> new ItemStack(Material.PIGLIN_HEAD);
            default -> MobHeadConfig.MOB_HEADS.get().get(entityType);
        };
    }
}
