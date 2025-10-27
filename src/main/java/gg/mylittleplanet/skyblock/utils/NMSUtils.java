package gg.mylittleplanet.skyblock.utils;

import lombok.experimental.UtilityClass;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class NMSUtils {

    public static void destroyBlock(@NotNull Player player, @NotNull Block block, boolean dropBlock) {
        final ServerLevel level = ((CraftWorld) block.getWorld()).getHandle();
        final BlockPos pos = new BlockPos(block.getX(), block.getY(), block.getZ());
        level.destroyBlock(pos, dropBlock, ((CraftPlayer) player).getHandle());
    }
}
