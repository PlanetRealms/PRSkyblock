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
    private boolean useJumpingAnimation = false;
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
            final World world = hookLoc.getWorld();
            world.spawnParticle(Particle.DRIPPING_LAVA, lavaLoc, 15, 0.4, 0.4, 0.4, 0.02);

            fishStartLocation = lavaLoc.clone();
            fishBiteTriggered = true;
            fishAnimationTicks = 0;

            // 5% chance for jumping animation
            useJumpingAnimation = RANDOM.nextDouble() < 0.5; // FIXME BRING BACK TO 0.05

            System.out.println("Fish bite started at: " + lavaLoc +
                    (useJumpingAnimation ? " (JUMPING!)" : " (normal)"));
        }
    }

    private void updateFishAnimation(Location hookLoc) {
        if (fishStartLocation == null || !fishBiteTriggered) return;

        fishAnimationTicks++;

        final World world = hookLoc.getWorld();
        if (world == null) return;

        Location currentPos;

        if (useJumpingAnimation) {
            // JUMPING ANIMATION - 25 ticks
            currentPos = calculateJumpingPosition(hookLoc);
            if (fishAnimationTicks <= 25) {
                float progress = fishAnimationTicks / 25.0f;
                int particleCount = 3 + (int) (progress * 12);
                world.spawnParticle(Particle.DRIPPING_LAVA, currentPos, particleCount, 0.12, 0.12, 0.12, 0.02);

                if (RANDOM.nextFloat() < progress * 0.8f)
                    world.spawnParticle(Particle.BUBBLE_POP, currentPos, 2, 0.08, 0.08, 0.08, 0.0);
            }
        } else {
            // NORMAL LINE ANIMATION (YOUR LOGIC) - 25 ticks
            if (fishAnimationTicks > 25) return;

            // Progress from 0 to 1 (start location -> hook location)
            float progress = fishAnimationTicks / 25.0f;

            // Smooth cubic easing (ease out for natural deceleration)
            progress = 1.0f - (float) Math.pow(1.0f - progress, 3);

            // Interpolate position
            final double x = fishStartLocation.getX() + (hookLoc.getX() - fishStartLocation.getX()) * progress;
            final double y = fishStartLocation.getY() + (hookLoc.getY() - fishStartLocation.getY()) * progress;
            final double z = fishStartLocation.getZ() + (hookLoc.getZ() - fishStartLocation.getZ()) * progress;

            currentPos = new Location(world, x, y, z);

            // Spawn particles along the path (more intense near end)
            final int particleCount = 3 + (int)(progress * 12);
            world.spawnParticle(Particle.DRIPPING_LAVA, currentPos, particleCount, 0.08, 0.08, 0.08, 0.015);

            // Add bubble trail for extra effect
            if (RANDOM.nextBoolean())
                world.spawnParticle(Particle.BUBBLE_POP, currentPos, 1, 0.05, 0.05, 0.05, 0.0);
        }

        // Debug
        if (fishAnimationTicks % 8 == 0 && fishAnimationTicks <= 25) {
            System.out.println((useJumpingAnimation ? "JUMP" : "LINE") + " tick " + fishAnimationTicks +
                    ": " + String.format("%.1f", currentPos.distance(hookLoc)) + " blocks");
        }
    }

    private Location calculateJumpingPosition(Location hookLoc) {
        final float progress = Math.min(fishAnimationTicks / 25.0f, 1.0f);

        final double distance = fishStartLocation.distance(hookLoc);
        final double arcHeight = distance * 0.4;

        final double dx = hookLoc.getX() - fishStartLocation.getX();
        final double dy = hookLoc.getY() - fishStartLocation.getY();
        final double dz = hookLoc.getZ() - fishStartLocation.getZ();

        double x = fishStartLocation.getX() + dx * progress;
        double z = fishStartLocation.getZ() + dz * progress;

        final double yCurve = arcHeight * 4 * progress * (1 - progress);
        final double y = fishStartLocation.getY() + dy * progress + yCurve;

        final double wiggle = Math.sin(progress * Math.PI * 3) * 0.15;
        x += (dz * 0.3) * wiggle;
        z -= (dx * 0.3) * wiggle;

        return new Location(hookLoc.getWorld(), x, y, z);
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!fishHook.isValid()) return;

        if (!fishBiteTriggered && taskContext.getExecutionCount() >= biteWaitTicks)
            this.triggerFishBite();

        if (fishBiteTriggered)
            this.updateFishAnimation(fishHook.getLocation());
    }
}
