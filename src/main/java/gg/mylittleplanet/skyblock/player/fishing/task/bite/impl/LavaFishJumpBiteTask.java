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

    private void updateFishAnimation(Location hookLoc) {
        if (fishStartLocation == null || !fishBiteTriggered || fishAnimationTicks > 60) return; // SUPER SLOW: 60 ticks (3s)

        fishAnimationTicks++;

        final World world = hookLoc.getWorld();
        if (world == null) return;

        Location currentPos;

        if (fishAnimationTicks <= 12) {
            // JUMP 1: 0-12 ticks → LEFT side position
            float progress = fishAnimationTicks / 12.0f;
            Location jump1Target = getUniqueJumpTarget(fishStartLocation, hookLoc, 0.2f, 1.2f, 0);
            currentPos = interpolateWithArc(fishStartLocation, jump1Target, progress);
            spawnLavaDrops(world, currentPos);

        } else if (fishAnimationTicks <= 28) { // 16 TICKS UNDER LAVA!
            // SUBMERGE 1: 13-28 ticks → LONG under lava
            currentPos = getUniqueJumpTarget(fishStartLocation, hookLoc, 0.2f, 1.2f, 0).clone().subtract(0, 0.6, 0);
            spawnHeavyLavaDrops(world, currentPos);

        } else if (fishAnimationTicks <= 32) {
            // JUMP 2: 29-32 ticks → RIGHT side position (opposite direction)
            float progress = (fishAnimationTicks - 28) / 4.0f;
            Location jump2Target = getUniqueJumpTarget(fishStartLocation, hookLoc, 0.5f, -1.5f, 1);
            currentPos = interpolateWithArc(
                    getUniqueJumpTarget(fishStartLocation, hookLoc, 0.2f, 1.2f, 0),
                    jump2Target, progress);
            spawnLavaDrops(world, currentPos);

        } else if (fishAnimationTicks <= 52) { // 20 TICKS UNDER LAVA!
            // SUBMERGE 2: 33-52 ticks → EVEN LONGER under lava
            currentPos = getUniqueJumpTarget(fishStartLocation, hookLoc, 0.5f, -1.5f, 1).clone().subtract(0, 0.6, 0);
            spawnHeavyLavaDrops(world, currentPos);

        } else {
            // FINAL: 53-60 ticks → straight to hook
            float finalProgress = (fishAnimationTicks - 52) / 8.0f;
            Location finalStart = getUniqueJumpTarget(fishStartLocation, hookLoc, 0.5f, -1.5f, 1);
            currentPos = interpolateWithArc(finalStart, hookLoc, finalProgress);
            spawnLavaDrops(world, currentPos);
        }

        // Main trail
        float overallProgress = fishAnimationTicks / 60.0f;
        int particleCount = 3 + (int) (overallProgress * 12);
        world.spawnParticle(Particle.DRIPPING_LAVA, currentPos, particleCount, 0.12, 0.12, 0.12, 0.02);

        // Bubble accents
        if (RANDOM.nextFloat() < overallProgress * 0.8f)
            world.spawnParticle(Particle.BUBBLE_POP, currentPos, 2, 0.08, 0.08, 0.08, 0.0);
    }

    private Location getUniqueJumpTarget(Location start, Location hook, float progressToHook, float sideStrength, int jumpId) {
        Location target = start.clone();

        // Main progress toward hook
        double dx = hook.getX() - start.getX();
        double dz = hook.getZ() - start.getZ();

        // UNIQUE side positioning per jump (no repeats/backwards)
        double sideOffsetX, sideOffsetZ;
        switch (jumpId) {
            case 0: // Jump 1: LEFT
                sideOffsetX = Math.sin(Math.PI / 3) * sideStrength;
                sideOffsetZ = Math.cos(Math.PI / 3) * sideStrength;
                break;
            case 1: // Jump 2: RIGHT (opposite)
                sideOffsetX = -Math.sin(2 * Math.PI / 3) * sideStrength;
                sideOffsetZ = -Math.cos(2 * Math.PI / 3) * sideStrength;
                break;
            default: // Final: straight
                sideOffsetX = 0;
                sideOffsetZ = 0;
        }

        target.add(
                dx * progressToHook + sideOffsetX,
                0.6,
                dz * progressToHook + sideOffsetZ
        );

        return target;
    }


    private Location getVariantJumpTarget(Location start, Location hook, float progressToHook, float sideDir) {
        Location target = start.clone();

        // Main progress toward hook
        double dx = hook.getX() - start.getX();
        double dz = hook.getZ() - start.getZ();

        // SIDEWAYS variant (left/right zig-zag)
        double sideX = Math.sin(fishAnimationTicks * 0.3 + sideDir) * 0.8;
        double sideZ = Math.cos(fishAnimationTicks * 0.3 + sideDir) * 0.8;

        target.add(
                dx * progressToHook + sideX,
                0.6,
                dz * progressToHook + sideZ
        );

        return target;
    }

    private Location interpolateWithArc(Location start, Location target, float progress) {
        double dx = target.getX() - start.getX();
        double dy = target.getY() - start.getY();
        double dz = target.getZ() - start.getZ();

        double distance = start.distance(target);
        double arcHeight = distance * 0.3; // Slightly higher arc

        double x = start.getX() + dx * progress;
        double z = start.getZ() + dz * progress;
        double yCurve = arcHeight * 4 * progress * (1 - progress);
        double y = start.getY() + dy * progress + yCurve;

        // Subtle wiggle during arc
        double wiggle = Math.sin(progress * Math.PI * 3) * 0.1;
        x += (dz * 0.15) * wiggle;
        z -= (dx * 0.15) * wiggle;

        return new Location(start.getWorld(), x, y, z);
    }

    private void spawnLavaDrops(World world, Location pos) {
        if (RANDOM.nextFloat() < 0.6f) {
            Location dropPos = pos.clone().add((RANDOM.nextDouble() - 0.5) * 0.15, 0, (RANDOM.nextDouble() - 0.5) * 0.15);
            world.spawnParticle(Particle.DRIPPING_LAVA, dropPos, 1, 0, -0.08, 0, 0.015);
        }
    }

    private void spawnHeavyLavaDrops(World world, Location pos) {
        world.spawnParticle(Particle.DRIPPING_LAVA, pos, 8, 0.2, 0.2, 0.2, 0.03);
        world.spawnParticle(Particle.BUBBLE_POP, pos, 3, 0.1, 0.1, 0.1, 0.0);
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!fishHook.isValid()) return;
        if (fishBiteTriggered) {
            updateFishAnimation(fishHook.getLocation());
        }
    }
}
