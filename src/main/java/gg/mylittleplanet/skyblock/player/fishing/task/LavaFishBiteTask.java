package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class LavaFishBiteTask extends AbstractTask {

    private final @NotNull FishHook fishHook;

    // Fish bite detection & animation
    private boolean fishBiteTriggered = false;
    private Location fishStartLocation = null;
    private int fishAnimationTicks = 0;
    private static final Random RANDOM = new Random();
    private static final double MIN_FISH_DISTANCE = 1.75;
    private static final double MAX_FISH_DISTANCE = 5.5;
    private final int biteWaitTicks;

    public LavaFishBiteTask(@NotNull JavaPlugin plugin, @NotNull FishHook fishHook) {
        super(plugin);
        this.fishHook = fishHook;
        this.biteWaitTicks = fishHook.getMinWaitTime() + RANDOM.nextInt(fishHook.getMaxWaitTime() - fishHook.getMinWaitTime());
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(this::isValid)
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    private boolean isValid() {
        return fishHook.isValid();
    }

    private Location findRandomLavaLocation(Location hookLoc) {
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
                return candidate;
            }
        }
        return null;
    }

    private void triggerFishBite() {
        if (fishBiteTriggered) return;

        final Location hookLoc = fishHook.getLocation();
        final Location lavaLoc = findRandomLavaLocation(hookLoc);

        if (lavaLoc != null) {
            // Initial splash particles
            final World world = lavaLoc.getWorld();
            if (world != null) {
                world.spawnParticle(Particle.DRIPPING_LAVA, lavaLoc, 15, 0.4, 0.4, 0.4, 0.02);
            }

            fishStartLocation = lavaLoc.clone();
            fishBiteTriggered = true;
            fishAnimationTicks = 0;
            System.out.println("Fish bite started at: " + lavaLoc);
        }
    }

    private void updateFishAnimation(Location hookLoc) {
        if (fishStartLocation == null || !fishBiteTriggered) return;

        fishAnimationTicks++;

        // Animation runs for 25 ticks (1.25 seconds)
        if (fishAnimationTicks > 25) return;

        World world = hookLoc.getWorld();
        if (world == null) return;

        // Progress from 0 to 1 (start location -> hook location)
        float progress = fishAnimationTicks / 25.0f;

        // Smooth cubic easing (ease out for natural deceleration)
        progress = 1.0f - (float) Math.pow(1.0f - progress, 3);

        // Interpolate position
        double x = fishStartLocation.getX() + (hookLoc.getX() - fishStartLocation.getX()) * progress;
        double y = fishStartLocation.getY() + (hookLoc.getY() - fishStartLocation.getY()) * progress;
        double z = fishStartLocation.getZ() + (hookLoc.getZ() - fishStartLocation.getZ()) * progress;

        Location currentPos = new Location(world, x, y, z);

        // Spawn particles along the path (more intense near end)
        int particleCount = 3 + (int)(progress * 12);
        world.spawnParticle(Particle.DRIPPING_LAVA, currentPos, particleCount, 0.08, 0.08, 0.08, 0.015);

        // Add bubble trail for extra effect
        if (RANDOM.nextBoolean()) {
            world.spawnParticle(Particle.BUBBLE_POP, currentPos, 1, 0.05, 0.05, 0.05, 0.0);
        }

        // Debug every 5 ticks
        if (fishAnimationTicks % 5 == 0) {
            System.out.println("Fish anim tick " + fishAnimationTicks + ": " +
                    currentPos.toVector().distance(hookLoc.toVector()) + " blocks away");
        }
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!fishHook.isValid()) return;

        // Handle fish bite timing
        if (!fishBiteTriggered && taskContext.getExecutionCount() >= biteWaitTicks) {
            triggerFishBite();
        }

        // Update fish animation
        if (fishBiteTriggered) {
            updateFishAnimation(fishHook.getLocation());
        }
    }
}
