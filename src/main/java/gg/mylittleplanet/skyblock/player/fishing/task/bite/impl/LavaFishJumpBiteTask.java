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

public class LavaFishJumpBiteTask extends AbstractTask {
    private final @NotNull FishHook fishHook;
    private final @NotNull Location startLoc;

    private boolean fishBiteTriggered = false;
    private Location fishStartLocation = null;
    private int fishAnimationTicks = 0;
    private static final Random RANDOM = new Random();

    public LavaFishJumpBiteTask(@NotNull JavaPlugin plugin,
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
        System.out.println("JUMP bite started at: " + startLoc);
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

    private void updateFishAnimation(Location hookLoc) {
        if (fishStartLocation == null || !fishBiteTriggered || fishAnimationTicks > 25) return;

        fishAnimationTicks++;

        final World world = hookLoc.getWorld();
        if (world == null) return;

        Location currentPos = calculateJumpingPosition(hookLoc);
        
        float progress = fishAnimationTicks / 25.0f;
        int particleCount = 3 + (int) (progress * 12);
        world.spawnParticle(Particle.DRIPPING_LAVA, currentPos, particleCount, 0.12, 0.12, 0.12, 0.02);

        if (RANDOM.nextFloat() < progress * 0.8f)
            world.spawnParticle(Particle.BUBBLE_POP, currentPos, 2, 0.08, 0.08, 0.08, 0.0);
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!fishHook.isValid()) return;
        if (fishBiteTriggered) {
            updateFishAnimation(fishHook.getLocation());
        }
    }
}
