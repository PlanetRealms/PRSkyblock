package gg.mylittleplanet.skyblock.player.fishing.task.bite.impl;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class LavaFishLineBiteTask extends AbstractTask {
    private final @NotNull FishHook fishHook;
    private final @NotNull Location startLoc;

    private boolean fishBiteTriggered = false;
    private Location fishStartLocation = null;
    private int fishAnimationTicks = 0;
    private static final Random RANDOM = new Random();

    public LavaFishLineBiteTask(@NotNull JavaPlugin plugin,
                                @NotNull FishHook fishHook,
                                @NotNull Location startLoc) {
        super(plugin);
        this.fishHook = fishHook;
        this.startLoc = startLoc;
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

    @Override
    public void onStart(@NotNull TaskContext context) {
        final World world = startLoc.getWorld();
        if (world != null) {
            world.spawnParticle(Particle.DRIPPING_LAVA, startLoc, 15, 0.4, 0.4, 0.4, 0.02);
        }
        fishStartLocation = startLoc.clone();
        fishBiteTriggered = true;
        fishAnimationTicks = 0;
        System.out.println("LINE bite started at: " + startLoc);
    }

    private void updateFishAnimation(Location hookLoc) {
        if (fishStartLocation == null || !fishBiteTriggered) return;

        fishAnimationTicks++;
        if (fishAnimationTicks > 25) return;

        final World world = hookLoc.getWorld();
        if (world == null) return;

        // Progress from 0 to 1 (start location -> hook location)
        float progress = fishAnimationTicks / 25.0f;
        
        // Smooth cubic easing (ease out for natural deceleration)
        progress = 1.0f - (float) Math.pow(1.0f - progress, 3);
        
        // Interpolate position
        final double x = fishStartLocation.getX() + (hookLoc.getX() - fishStartLocation.getX()) * progress;
        final double y = fishStartLocation.getY() + (hookLoc.getY() - fishStartLocation.getY()) * progress;
        final double z = fishStartLocation.getZ() + (hookLoc.getZ() - fishStartLocation.getZ()) * progress;

        Location currentPos = new Location(world, x, y, z);

        // Spawn particles along the path (more intense near end)
        final int particleCount = 3 + (int)(progress * 12);
        world.spawnParticle(Particle.DRIPPING_LAVA, currentPos, particleCount, 0.08, 0.08, 0.08, 0.015);

        // Add bubble trail for extra effect
        if (RANDOM.nextBoolean())
            world.spawnParticle(Particle.BUBBLE_POP, currentPos, 1, 0.05, 0.05, 0.05, 0.0);
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!fishHook.isValid()) return;
        if (fishBiteTriggered) {
            updateFishAnimation(fishHook.getLocation());
        }
    }
}
