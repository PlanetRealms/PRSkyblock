package gg.mylittleplanet.skyblock.loot.nms;

import lombok.experimental.UtilityClass;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@UtilityClass
public class ExpDrops {

    // FIXME no idea if works???
    public static int getExpToDrop(@NotNull LivingEntity bukkitEntity, @Nullable LivingEntity bukkitKiller) {
        final var killer = bukkitKiller == null ? null : ((CraftLivingEntity) bukkitKiller).getHandle();
        final var entity = ((net.minecraft.world.entity.LivingEntity) bukkitEntity);
        return entity.getExperienceReward(((ServerLevel) entity.level()), killer);
    }
}
