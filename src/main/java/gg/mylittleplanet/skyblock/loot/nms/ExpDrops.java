package gg.mylittleplanet.skyblock.loot.nms;

import lombok.experimental.UtilityClass;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@UtilityClass
public class ExpDrops {

    public static int getExpToDrop(@NotNull LivingEntity bukkitEntity, @Nullable Entity bukkitKiller) {
        final var killer = bukkitKiller == null ? null : ((CraftEntity) bukkitKiller).getHandle();
        final var entity = ((CraftLivingEntity) bukkitEntity).getHandle();
        return entity.getExperienceReward(((ServerLevel) entity.level()), killer);
    }
}
