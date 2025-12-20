package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.fishing.task.bite.impl.LavaFishJumpBiteTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.impl.LavaFishLineBiteTask;
import gg.mylittleplanet.toolkit.task.TaskContext;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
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

    public static @Nullable TaskContext startRandomFishBite(@NotNull FishHook fishHook) {
        final Location hookLoc = fishHook.getLocation();
        final Location lavaLoc = findRandomLavaLocation(hookLoc);
        System.out.println("LAVA LOC = " + lavaLoc);

        if (lavaLoc == null) return null;

        final var task = RANDOM.nextDouble() > 0.5
                ? new LavaFishLineBiteTask(INSTANCE, fishHook, lavaLoc)
                : new LavaFishJumpBiteTask(INSTANCE, fishHook, lavaLoc);
        return INSTANCE.getTaskScheduler().schedule(task);
    }

    private static Location findRandomLavaLocation(Location hookLoc) {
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

            if ((block.getType() == Material.LAVA || block.getType() == Material.LAVA_CAULDRON) &&
                    (below.getType() == Material.LAVA || below.getType() == Material.LAVA_CAULDRON)) {
                return candidate.subtract(0, 0.35, 0);
            }
        }
        return null;
    }
}
