package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.fishing.task.LavaFishCatchTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.impl.FishJumpBiteTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.impl.FishLineBiteTask;
import gg.mylittleplanet.toolkit.task.TaskContext;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class LavaFishingBiteTask {
    private static final double MIN_FISH_DISTANCE = 1.75;
    private static final double MAX_FISH_DISTANCE = 5.5;
    private static final Random RANDOM = new Random();

    public static @Nullable TaskContext startRandomFishBite(@NotNull FishHook fishHook, @NotNull ArmorStand carrier, double baseY) {
        final Location hookLoc = fishHook.getLocation();
        final Location startLoc = findRandomStartLocation(hookLoc);
        System.out.println("START LOC = " + startLoc);

        if (startLoc == null) return null;

        final FishType fishType = startLoc.getBlock().getType() == Material.LAVA ? FishType.LAVA : FishType.WATER;

        final var task = RANDOM.nextDouble() > 0.5
                ? new FishLineBiteTask(INSTANCE, fishHook, startLoc, fishType)
                : new FishJumpBiteTask(INSTANCE, fishHook, startLoc, fishType);
        final var biteCtx = INSTANCE.getTaskScheduler().schedule(task);
    //    INSTANCE.getTaskScheduler().schedule(new LavaFishCatchTask(INSTANCE, fishHook, carrier, baseY, fishType));
        return biteCtx;
    }

    private static Location findRandomStartLocation(Location hookLoc) {
        final World world = hookLoc.getWorld();
        if (world == null) return null;

        for (int attempts = 0; attempts < 50; attempts++) {
            final double angle = RANDOM.nextDouble() * 2 * Math.PI;
            final double distance = MIN_FISH_DISTANCE + (RANDOM.nextDouble() * (MAX_FISH_DISTANCE - MIN_FISH_DISTANCE));
            final double x = hookLoc.getX() + Math.cos(angle) * distance;
            final double z = hookLoc.getZ() + Math.sin(angle) * distance;
            final double y = hookLoc.getY();

            final Location candidate = new Location(world, x, y, z);

            if (hookLoc.distance(candidate) < MIN_FISH_DISTANCE) continue;

            final Block block = candidate.getBlock();
            final Block below = block.getRelative(0, -1, 0);

            if (block.getType() == Material.LAVA && below.getType() == Material.LAVA ||
                    block.getType() == Material.WATER && below.getType() == Material.WATER) {
                return candidate.subtract(0, 0.35, 0);
            }
        }
        return null;
    }

    public enum FishType {
        LAVA,
        WATER
    }
}
