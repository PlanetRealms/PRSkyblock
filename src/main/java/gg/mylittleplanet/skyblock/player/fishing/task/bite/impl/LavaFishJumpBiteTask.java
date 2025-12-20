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

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Dolphin-style lava jump bite:
 * - 1–4 low jumps depending on distance from startLoc to hook
 * - Each jump arcs toward the hook with some sideways variability
 * - Small splash when hitting lava between jumps
 */
public class LavaFishJumpBiteTask extends AbstractTask {

    private static final Random RANDOM = new Random();

    private final @NotNull FishHook fishHook;
    private final @NotNull Location startLoc;

    private boolean fishBiteTriggered = false;
    private Location fishStartLocation = null;

    // Global tick counter (optional, mainly for safety / debugging)
    private int fishAnimationTicks = 0;

    // Jump-chain state
    private int totalJumps;
    private int currentJumpIndex;
    private int currentPhaseTick;
    private final List<Location> jumpTargets = new ArrayList<>();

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
            world.spawnParticle(Particle.DRIPPING_LAVA, startLoc, 12, 0.3, 0.3, 0.3, 0.02);
        }

        this.fishStartLocation = startLoc.clone();
        this.fishBiteTriggered = true;
        this.fishAnimationTicks = 0;

        // Distance-based jump count
        this.totalJumps = computeJumpCount(fishStartLocation, fishHook.getLocation());
        this.currentJumpIndex = 0;
        this.currentPhaseTick = 0;

        this.jumpTargets.clear();
        prepareJumpTargets(fishStartLocation, fishHook.getLocation());

        System.out.println(
                "[LavaFishDolphinJumpBiteTask] JUMP bite started at: "
                        + startLoc
                        + " dist=" + fishStartLocation.distance(fishHook.getLocation())
                        + " jumps=" + totalJumps
        );
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        if (!fishHook.isValid()) return;
        if (!fishBiteTriggered || fishStartLocation == null) return;

        fishAnimationTicks++;

        // Hard safety cap (e.g. 200 ticks ~ 10s)
        if (fishAnimationTicks > 200) {
            context.cancel();
            return;
        }

        if (currentJumpIndex >= totalJumps) {
            // All jumps done → stop task
            context.cancel();
            return;
        }

        World world = fishHook.getWorld();
        if (world == null) return;

        Location from = (currentJumpIndex == 0)
                ? fishStartLocation
                : jumpTargets.get(currentJumpIndex - 1);
        Location to = jumpTargets.get(currentJumpIndex);

        // Per-jump timings (kept stable across attempts)
        final int jumpDuration = 10;      // ticks in air (0.5s)
        final int submergeDuration = 6;   // ticks under lava between jumps
        final int totalPhase = jumpDuration + submergeDuration;

        int phaseTick = currentPhaseTick % totalPhase;
        Location currentPos;

        if (phaseTick < jumpDuration) {
            // In-air dolphin jump
            float progress = phaseTick / (float) jumpDuration; // 0..1
            currentPos = interpolateDolphinArc(from, to, progress);
            spawnTrail(world, currentPos);
        } else {
            // Under lava / splash at landing
            currentPos = to.clone().subtract(0, 0.4, 0);

            // Splash at the first submerge tick
            if (phaseTick == jumpDuration) {
                spawnSplash(world, to);
            }

            world.spawnParticle(Particle.DRIPPING_LAVA, currentPos, 6, 0.20, 0.15, 0.20, 0.04);
            world.spawnParticle(Particle.BUBBLE_POP, currentPos, 3, 0.10, 0.10, 0.10, 0.0);
        }

        currentPhaseTick++;

        // Finished this jump+submerge, move to next jump
        if (currentPhaseTick >= totalPhase) {
            currentPhaseTick = 0;
            currentJumpIndex++;
        }
    }

    // -----------------------
    // Jump path setup
    // -----------------------

    private int computeJumpCount(@NotNull Location start, @NotNull Location hook) {
        double dx = hook.getX() - start.getX();
        double dz = hook.getZ() - start.getZ();
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);

        if (horizontalDist < 1.5) {
            return 1;          // very close → 1 jump
        } else if (horizontalDist < 3.0) {
            return 2;          // medium → 2 jumps
        } else if (horizontalDist < 5.0) {
            return 3;          // far → 3 jumps
        } else {
            return 4;          // very far → 4 jumps max
        }
    }

    private void prepareJumpTargets(@NotNull Location start, @NotNull Location hook) {
        Location from = start.clone();
        jumpTargets.clear();

        for (int i = 0; i < totalJumps; i++) {
            // Progress factor toward hook for this jump
            double t;
            if (i == totalJumps - 1) {
                t = 1.0; // last jump must end on hook
            } else {
                // Spread intermediate waypoints roughly along the path
                t = (double) (i + 1) / totalJumps;
            }

            double baseX = start.getX() + (hook.getX() - start.getX()) * t;
            double baseZ = start.getZ() + (hook.getZ() - start.getZ()) * t;
            double baseY = start.getY();

            // Side offset: alternate left/right with some randomness
            double sideDir = (i % 2 == 0 ? 1.0 : -1.0);
            double sideStrength = 0.4 + RANDOM.nextDouble() * 0.6; // ~0.4–1.0 blocks

            double pathDx = hook.getX() - start.getX();
            double pathDz = hook.getZ() - start.getZ();
            double len = Math.sqrt(pathDx * pathDx + pathDz * pathDz);
            double offX = 0;
            double offZ = 0;
            if (len > 0.0001) {
                offX = -pathDz / len * sideDir * sideStrength;
                offZ =  pathDx / len * sideDir * sideStrength;
            }

            Location target = new Location(
                    start.getWorld(),
                    baseX + offX,
                    baseY,
                    baseZ + offZ
            );

            // Force last jump to land exactly on the hook
            if (i == totalJumps - 1) {
                target = hook.clone();
            }

            jumpTargets.add(target);
            from = target;
        }
    }

    // -----------------------
    // Motion & particles
    // -----------------------

    private Location interpolateDolphinArc(Location start, Location target, float progress) {
        double dx = target.getX() - start.getX();
        double dy = target.getY() - start.getY();
        double dz = target.getZ() - start.getZ();

        double distanceXZ = Math.sqrt(dx * dx + dz * dz);

        // Low arc: about 0.7–1.0 blocks at typical distances
        double arcHeight = Math.min(1.0, 0.35 * distanceXZ);

        double x = start.getX() + dx * progress;
        double z = start.getZ() + dz * progress;
        double yCurve = arcHeight * 4 * progress * (1 - progress);
        double y = start.getY() + dy * progress + yCurve;

        // Gentle wiggle perpendicular to direction
        double wiggle = Math.sin(progress * Math.PI * 2) * 0.15;
        if (distanceXZ > 0.0001) {
            double nx = -dz / distanceXZ;
            double nz =  dx / distanceXZ;
            x += nx * wiggle;
            z += nz * wiggle;
        }

        return new Location(start.getWorld(), x, y, z);
    }

    private void spawnTrail(World world, Location pos) {
        // Main lava drip trail
        world.spawnParticle(Particle.DRIPPING_LAVA, pos, 3, 0.08, 0.08, 0.08, 0.02);

        // Occasional bubble accents
        if (RANDOM.nextFloat() < 0.4f) {
            world.spawnParticle(Particle.BUBBLE_POP, pos, 1, 0.07, 0.07, 0.07, 0.0);
        }
    }

    private void spawnSplash(World world, Location pos) {
        Location splashLoc = pos.clone().add(0, 0.1, 0);

        // Lava splash
        world.spawnParticle(Particle.LAVA, splashLoc, 6, 0.25, 0.10, 0.25, 0.01);
        world.spawnParticle(Particle.DRIPPING_LAVA, splashLoc, 10, 0.20, 0.20, 0.20, 0.05);

        // Optional: sound hook (uncomment & pick your sound if desired)
        // world.playSound(splashLoc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 0.7f, 0.9f + RANDOM.nextFloat() * 0.2f);
    }
}
