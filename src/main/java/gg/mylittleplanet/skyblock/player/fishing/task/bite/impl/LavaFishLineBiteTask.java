package gg.mylittleplanet.skyblock.player.fishing.task.bite.impl;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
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
    private int totalDurationTicks; // per‑bite variability

    // Curved path control
    private Location control1;
    private Location control2;
    private int segments; // 1 or 2 segments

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
            // Initial splash/bloop where the fish starts
            world.spawnParticle(Particle.DRIPPING_LAVA, startLoc, 12, 0.35, 0.35, 0.35, 0.02);
            world.spawnParticle(Particle.LAVA, startLoc, 4, 0.30, 0.15, 0.30, 0.01);

            world.playSound(
                    startLoc,
                    Sound.BLOCK_LAVA_POP,
                    0.6f,
                    0.8f + RANDOM.nextFloat() * 0.3f
            );
        }

        fishStartLocation = startLoc.clone();
        fishBiteTriggered = true;
        fishAnimationTicks = 0;

        // Travel time: 40–59 ticks (~2–3 seconds)
        this.totalDurationTicks = 40 + RANDOM.nextInt(20);

        // Precompute a slightly curved path
        prepareControlPoints(fishStartLocation, fishHook.getLocation());

        System.out.println("LINE bite started at: " + startLoc
                + " duration=" + totalDurationTicks + " ticks"
                + " segments=" + segments);
    }

    private void prepareControlPoints(@NotNull Location start, @NotNull Location hook) {
        double dx = hook.getX() - start.getX();
        double dz = hook.getZ() - start.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);

        // Perpendicular for sideways offsets
        double nx = 0, nz = 0;
        if (len > 0.0001) {
            nx = -dz / len;
            nz =  dx / len;
        }

        // Random sideways strength scaled by distance
        double baseSide = Math.min(0.9, 0.25 + len * 0.1); // ~0.25–0.9 blocks

        // Decide if we use 1 or 2 segments
        this.segments = RANDOM.nextBoolean() ? 1 : 2;

        // First control point (mild bend)
        double t1 = 0.45 + RANDOM.nextDouble() * 0.15; // 0.45–0.60 along the path
        double sideDir1 = RANDOM.nextBoolean() ? 1.0 : -1.0;
        double side1 = baseSide * (0.7 + RANDOM.nextDouble() * 0.6); // 0.7–1.3 of base

        control1 = new Location(
                start.getWorld(),
                start.getX() + dx * t1 + nx * sideDir1 * side1,
                start.getY() + (hook.getY() - start.getY()) * t1,
                start.getZ() + dz * t1 + nz * sideDir1 * side1
        );

        if (segments == 2) {
            // Second control, closer to hook, opposite side → soft S‑curve
            double t2 = 0.75 + RANDOM.nextDouble() * 0.15; // 0.75–0.90
            double sideDir2 = -sideDir1;
            double side2 = baseSide * (0.4 + RANDOM.nextDouble() * 0.6); // 0.4–1.0 of base

            control2 = new Location(
                    start.getWorld(),
                    start.getX() + dx * t2 + nx * sideDir2 * side2,
                    start.getY() + (hook.getY() - start.getY()) * t2,
                    start.getZ() + dz * t2 + nz * sideDir2 * side2
            );
        } else {
            control2 = null;
        }
    }

    private void updateFishAnimation(Location hookLoc) {
        if (fishStartLocation == null || !fishBiteTriggered) return;

        fishAnimationTicks++;
        if (fishAnimationTicks > totalDurationTicks) return;

        final World world = hookLoc.getWorld();
        if (world == null) return;

        // Normalized 0..1 time
        float t = fishAnimationTicks / (float) totalDurationTicks;
        // Mild ease-in but steady toward the end (no strong slow-down)
        float eased = 0.3f * t * t + 0.7f * t;

        Location p0 = fishStartLocation;
        Location p1 = control1;
        Location p2 = (segments == 2 ? control2 : hookLoc);

        Location currentPos;
        if (segments == 1) {
            // Two‑segment polyline: start -> control1 -> hook
            if (eased < 0.5f) {
                float local = eased / 0.5f; // 0..1
                currentPos = lerpLocation(p0, p1, local);
            } else {
                float local = (eased - 0.5f) / 0.5f; // 0..1
                currentPos = lerpLocation(p1, hookLoc, local);
            }
        } else {
            // Three‑segment polyline: start -> c1 -> c2 -> hook
            if (eased < 0.33f) {
                float local = eased / 0.33f;
                currentPos = lerpLocation(p0, p1, local);
            } else if (eased < 0.66f) {
                float local = (eased - 0.33f) / 0.33f;
                currentPos = lerpLocation(p1, p2, local);
            } else {
                float local = (eased - 0.66f) / 0.34f;
                currentPos = lerpLocation(p2, hookLoc, local);
            }
        }

        // Gentle vertical bobbing early/mid-path only
        double bobAmp = 0.15 * (1.0 - t * 1.5f);  // Fade bobbing toward end
        if (t < 0.75f) {
            double bob = Math.sin(t * Math.PI * 2.0) * bobAmp * smoothBell(t);
            currentPos.setY(currentPos.getY() + bob);
        }


        // Particle intensity: starts subtle, builds toward the hook
        float intensity = 0.3f + 0.7f * t;
        int particleCount = 2 + (int) (intensity * 8);

        // Main lava trail
        world.spawnParticle(
                Particle.DRIPPING_LAVA,
                currentPos,
                particleCount,
                0.07, 0.07, 0.07,
                0.02
        );

        // Subtle flames along the line
        if (RANDOM.nextFloat() < 0.25f) {
            world.spawnParticle(
                    Particle.FLAME,
                    currentPos,
                    1,
                    0.03, 0.03, 0.03,
                    0.0
            );
        }

        // Occasional soft smoke more toward the hook
        if (RANDOM.nextFloat() < 0.1f + 0.2f * t) {
            world.spawnParticle(
                    Particle.SMALL_FLAME,
                    currentPos,
                    1,
                    0.08, 0.08, 0.08,
                    0.01
            );
        }

        // Occasional bubbles; slightly more common near the hook
        if (RANDOM.nextFloat() < 0.2f + 0.4f * t) {
            world.spawnParticle(
                    Particle.BUBBLE_POP,
                    currentPos,
                    1,
                    0.05, 0.05, 0.05,
                    0.0
            );
        }

        // Ambient crackle every 10 ticks along the path
        if (fishAnimationTicks % 10 == 0) {
            world.playSound(
                    currentPos,
                    Sound.BLOCK_FIRE_AMBIENT,
                    0.25f,
                    0.9f + RANDOM.nextFloat() * 0.2f
            );
        }

        // Stronger lava pops near the hook
        if (t > 0.9f && fishAnimationTicks % 5 == 0) {
            world.spawnParticle(Particle.LAVA, currentPos, 3, 0.15, 0.10, 0.15, 0.01);
            world.playSound(
                    currentPos,
                    Sound.BLOCK_LAVA_POP,
                    0.7f,
                    1.0f + RANDOM.nextFloat() * 0.3f
            );
        }
    }

    private Location lerpLocation(Location a, Location b, float t) {
        double x = a.getX() + (b.getX() - a.getX()) * t;
   //     double y = a.getY() + (b.getY() - a.getY()) * t;
        double z = a.getZ() + (b.getZ() - a.getZ()) * t;
        return new Location(a.getWorld(), x, a.y(), z);
    }

    /**
     * Bell-shaped weight (0 at start/end, 1 around middle) to keep wiggle subtle
     * near start/end and strongest mid-path.
     */
    private double smoothBell(float t) {
        // Simple 0..1..0 curve: 4t(1-t)
        return 4.0 * t * (1.0 - t);
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!fishHook.isValid()) return;
        if (fishBiteTriggered) {
            updateFishAnimation(fishHook.getLocation());
        }
    }
}
