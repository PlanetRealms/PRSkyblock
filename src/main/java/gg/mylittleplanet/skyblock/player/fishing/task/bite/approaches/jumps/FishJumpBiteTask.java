package gg.mylittleplanet.skyblock.player.fishing.task.bite.approaches.jumps;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.*;
import org.bukkit.entity.FishHook;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FishJumpBiteTask extends FishingBiteTask {
    private static final Random RANDOM = new Random();

    // Water: blue-to-aqua
    private static final Color WATER_START = Color.fromRGB(30, 90, 180);
    private static final Color WATER_END = Color.fromRGB(100, 200, 220);

    // Lava: dark gray smoke to light ashy gray
    private static final Color LAVA_START = Color.fromRGB(60, 50, 45);
    private static final Color LAVA_END = Color.fromRGB(140, 130, 120);

    // Timing
    private static final int JUMP_TICKS = 16;      // Longer airtime for higher jumps
    private static final int SUBMERGE_TICKS = 8;
    private static final int PHASE_TICKS = JUMP_TICKS + SUBMERGE_TICKS;
    private static final int TRAIL_LENGTH = 8;

    // Arc tuning
    private static final double BASE_ARC_HEIGHT = 0.8;
    private static final double ARC_HEIGHT_SCALE = 0.35;
    private static final double MAX_ARC_HEIGHT = 2.2;

    // Lateral offset tuning
    private static final double SIDE_OFFSET_MIN = 0.5;
    private static final double SIDE_OFFSET_RANGE = 0.8;

    // Instance Fields
    private final @NotNull FishHook fishHook;
    private final @NotNull FishingLiquidType liquidType;
    private final @NotNull Location startLoc;
    private final @NotNull List<Location> trailHistory = new ArrayList<>();

    private List<Location> jumpTargets = new ArrayList<>();
    private int totalJumps;
    private int jumpIndex;
    private int phaseTick;

    public FishJumpBiteTask(@NotNull FishingFloatHookTask floatHookTask,
                            @NotNull Location startLoc,
                            @NotNull FishingLiquidType liquidType) {
        super(floatHookTask);
        this.fishHook = floatHookTask.getFishHook();
        this.liquidType = liquidType;
        this.startLoc = startLoc.clone();
    }

    private boolean isLava() {
        return this.liquidType == FishingLiquidType.LAVA;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(ctx -> this.jumpIndex < this.totalJumps)
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        Location hookLoc = this.fishHook.getLocation();
        double dist = this.startLoc.distanceSquared(hookLoc);
        this.totalJumps = dist < 4 ? 1 : dist < 16 ? 2 : dist < 36 ? 3 : 4;
        this.jumpTargets = this.buildJumpTargets(hookLoc);
        this.jumpIndex = 0;
        this.phaseTick = 0;

        World world = this.startLoc.getWorld();
        if (world != null) this.spawnSplash(world, this.startLoc, false);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Path Calculation
    // ─────────────────────────────────────────────────────────────────────────────

    private @NotNull List<Location> buildJumpTargets(@NotNull Location hook) {
        List<Location> targets = new ArrayList<>();
        double dx = hook.getX() - this.startLoc.getX();
        double dz = hook.getZ() - this.startLoc.getZ();
        double len = Math.hypot(dx, dz);

        for (int i = 0; i < this.totalJumps; i++) {
            if (i == this.totalJumps - 1) {
                targets.add(hook.clone());
                continue;
            }
            double t = (double) (i + 1) / this.totalJumps;
            double sideDir = (i % 2 == 0) ? 1.0 : -1.0;
            double sideStrength = SIDE_OFFSET_MIN + RANDOM.nextDouble() * SIDE_OFFSET_RANGE;
            double perpX = len > 0.01 ? (-dz / len) * sideDir * sideStrength : 0;
            double perpZ = len > 0.01 ? (dx / len) * sideDir * sideStrength : 0;

            targets.add(new Location(this.startLoc.getWorld(),
                    this.startLoc.getX() + dx * t + perpX,
                    this.startLoc.getY(),
                    this.startLoc.getZ() + dz * t + perpZ));
        }
        return targets;
    }

    private @NotNull Location getArcPosition(@NotNull Location from, @NotNull Location to, float progress) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double distXZ = Math.hypot(dx, dz);
        double arcHeight = Math.min(MAX_ARC_HEIGHT, BASE_ARC_HEIGHT + distXZ * ARC_HEIGHT_SCALE);

        double x = from.getX() + dx * progress;
        double z = from.getZ() + dz * progress;
        double y = from.getY() + arcHeight * 4.0 * progress * (1.0 - progress);

        // Subtle wiggle
        double wiggle = Math.sin(progress * Math.PI * 2.5) * 0.08;
        double nx = distXZ > 0.01 ? -dz / distXZ : 0;
        double nz = distXZ > 0.01 ? dx / distXZ : 0;

        return new Location(from.getWorld(), x + nx * wiggle, y, z + nz * wiggle);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Color Utilities
    // ─────────────────────────────────────────────────────────────────────────────

    private @NotNull Color lerpColor(@NotNull Color a, @NotNull Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return Color.fromRGB(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private @NotNull Particle.DustOptions dust(float progress, float size) {
        Color start = isLava() ? LAVA_START : WATER_START;
        Color end = isLava() ? LAVA_END : WATER_END;
        return new Particle.DustOptions(lerpColor(start, end, progress), size);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Particle Effects
    // ─────────────────────────────────────────────────────────────────────────────

    private void spawnSplash(@NotNull World world, @NotNull Location loc, boolean isEntry) {
        Location pos = loc.clone().add(0, 0.15, 0);
        boolean isFinal = this.jumpIndex == this.totalJumps - 1;
        float intensity = (isEntry && isFinal) ? 1.4f : 1.0f;

        if (isLava()) {
            world.spawnParticle(Particle.LAVA, pos, (int) (8 * intensity), 0.2, 0.1, 0.2, 0);
            world.spawnParticle(Particle.SMOKE, pos, (int) (6 * intensity), 0.15, 0.1, 0.15, 0.03);
            world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, pos, (int) (2 * intensity), 0.1, 0.05, 0.1, 0.01);
            world.playSound(loc, Sound.BLOCK_LAVA_POP, 0.6f * intensity, 0.7f + RANDOM.nextFloat() * 0.3f);
        } else {
            for (int i = 0; i < (int) (8 * intensity); i++) {
                world.spawnParticle(Particle.DUST, pos, 1, 0.2, 0.1, 0.2, 0, dust(0.3f + RANDOM.nextFloat() * 0.4f, 1.0f));
            }
            world.spawnParticle(Particle.SPLASH, pos, (int) (14 * intensity), 0.2, 0.08, 0.2, 0.1);
            world.spawnParticle(Particle.BUBBLE_POP, pos, (int) (5 * intensity), 0.12, 0.05, 0.12, 0.02);
            world.playSound(loc, isEntry ? Sound.ENTITY_FISHING_BOBBER_SPLASH : Sound.ENTITY_DOLPHIN_JUMP,
                    0.6f * intensity, 1.0f + RANDOM.nextFloat() * 0.2f);
        }
    }

    private void spawnAirborneEffects(@NotNull World world, @NotNull Location pos, float progress, int tick) {
        if (tick == 0) {
            Location from = this.jumpIndex == 0 ? this.startLoc : this.jumpTargets.get(this.jumpIndex - 1);
            spawnSplash(world, from, false);
        }

        // Update and render trail
        this.trailHistory.add(pos.clone());
        while (this.trailHistory.size() > TRAIL_LENGTH) this.trailHistory.removeFirst();
        spawnTrail(world);

        // Body glow / smoke puff
        if (isLava()) {
            world.spawnParticle(Particle.SMALL_FLAME, pos, 2, 0.03, 0.03, 0.03, 0.008);
            for (int i = 0; i < 2; i++) {
                world.spawnParticle(Particle.DUST, pos, 1, 0.04, 0.03, 0.04, 0, dust(0.7f, 1.2f));
            }
        } else {
            for (int i = 0; i < 3; i++) {
                world.spawnParticle(Particle.DUST, pos, 1, 0.04, 0.03, 0.04, 0, dust(0.8f, 1.1f));
            }
        }

        // Accents every other tick
        if (tick % 2 == 0) {
            if (isLava()) {
                world.spawnParticle(Particle.SMOKE, pos, 1, 0.1, 0.05, 0.1, 0.01);
                if (RANDOM.nextFloat() < 0.2f) {
                    world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, pos, 1, 0.05, 0.03, 0.05, 0.005);
                }
            } else {
                world.spawnParticle(Particle.DUST, pos, 2, 0.1, 0.06, 0.1, 0, dust(progress, 0.7f));
                if (RANDOM.nextFloat() < 0.4f) world.spawnParticle(Particle.RAIN, pos, 1, 0.08, 0.04, 0.08, 0);
            }
        }

        // Apex glint
        if (progress > 0.4f && progress < 0.6f && tick % 3 == 0) {
            if (isLava()) {
                world.spawnParticle(Particle.FLAME, pos, 1, 0.02, 0.02, 0.02, 0.002);
            } else {
                world.spawnParticle(Particle.END_ROD, pos, 1, 0.02, 0.02, 0.02, 0.003);
            }
        }
    }

    private void spawnTrail(@NotNull World world) {
        int size = this.trailHistory.size();
        if (size < 2) return;

        for (int i = 0; i < size; i++) {
            Location pos = this.trailHistory.get(i);
            float fade = (float) i / size;
            float particleSize = 0.5f + 0.9f * fade;

            // Both use dust trail now
            world.spawnParticle(Particle.DUST, pos, 1, 0.015, 0.015, 0.015, 0, dust(fade, particleSize));

            // Lava gets wispy smoke, water gets mist
            if (isLava() && fade > 0.3f && i % 2 == 0) {
                world.spawnParticle(Particle.SMALL_FLAME, pos, 1, 0.02, 0.02, 0.02, 0.003);
            } else if (!isLava() && i % 2 == 0 && fade > 0.5f) {
                world.spawnParticle(Particle.CLOUD, pos, 1, 0.02, 0.02, 0.02, 0.001);
            }
        }
    }

    private void spawnSubmergedEffects(@NotNull World world, @NotNull Location pos, int tick) {
        if (tick == 0) {
            spawnSplash(world, this.jumpTargets.get(this.jumpIndex), true);
            this.trailHistory.clear();
        }

        if (tick % 2 != 0) return;

        if (isLava()) {
            world.spawnParticle(Particle.SMOKE, pos, 2, 0.08, 0.03, 0.08, 0.005);
            if (RANDOM.nextFloat() < 0.25f) {
                world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, pos, 1, 0.04, 0.02, 0.04, 0.003);
            }
        } else {
            world.spawnParticle(Particle.BUBBLE, pos, 2, 0.08, 0.04, 0.08, 0.02);
            world.spawnParticle(Particle.DUST, pos, 1, 0.05, 0.02, 0.05, 0, dust(0.5f, 0.6f));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Main Loop
    // ─────────────────────────────────────────────────────────────────────────────

    @Override
    public void execute(@NotNull TaskContext context) {
        World world = this.startLoc.getWorld();
        if (world == null) return;

        Location from = this.jumpIndex == 0 ? this.startLoc : this.jumpTargets.get(this.jumpIndex - 1);
        Location to = this.jumpTargets.get(this.jumpIndex);

        if (this.phaseTick < JUMP_TICKS) {
            // Airborne phase
            float progress = (float) this.phaseTick / JUMP_TICKS;
            Location pos = getArcPosition(from, to, progress);
            spawnAirborneEffects(world, pos, progress, this.phaseTick);
        } else {
            // Submerged phase
            int subTick = this.phaseTick - JUMP_TICKS;
            Location pos = to.clone().subtract(0, 0.2, 0);
            spawnSubmergedEffects(world, pos, subTick);
        }

        this.phaseTick++;

        if (this.phaseTick >= PHASE_TICKS) {
            this.phaseTick = 0;
            this.jumpIndex++;
        }
    }
}