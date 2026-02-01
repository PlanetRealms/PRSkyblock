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

/**
 * Dolphin-style fish jump bite task with polished particle effects.
 * The fish breaches the surface in graceful arcs, creating splashes
 * and leaving trails as it approaches the hook.
 */
public class FishJumpBiteTask extends FishingBiteTask {
    private static final Random RANDOM = new Random();

    // ─────────────────────────────────────────────────────────────────────────────
    // Color Palettes (matching line task aesthetic)
    // ─────────────────────────────────────────────────────────────────────────────
    private static final Color WATER_COLOR_START = Color.fromRGB(30, 90, 180);
    private static final Color WATER_COLOR_MID = Color.fromRGB(80, 180, 220);
    private static final Color WATER_COLOR_END = Color.fromRGB(180, 240, 255);

    private static final Color LAVA_COLOR_START = Color.fromRGB(180, 5, 0);
    private static final Color LAVA_COLOR_MID = Color.fromRGB(255, 80, 0);
    private static final Color LAVA_COLOR_END = Color.fromRGB(255, 200, 50);

    // ─────────────────────────────────────────────────────────────────────────────
    // Timing Constants
    // ─────────────────────────────────────────────────────────────────────────────
    private static final int JUMP_DURATION_TICKS = 12;
    private static final int SUBMERGE_DURATION_TICKS = 8;
    private static final int TOTAL_PHASE_TICKS = JUMP_DURATION_TICKS + SUBMERGE_DURATION_TICKS;

    // ─────────────────────────────────────────────────────────────────────────────
    // Instance Fields
    // ─────────────────────────────────────────────────────────────────────────────
    private final @NotNull FishHook fishHook;
    private final @NotNull FishingLiquidType liquidType;
    private final @NotNull Location startLoc;

    private @NotNull List<Location> jumpTargets = new ArrayList<>();
    private int totalJumps;
    private int currentJumpIndex;
    private int currentPhaseTick;

    public FishJumpBiteTask(@NotNull FishingFloatHookTask floatHookTask,
                            @NotNull Location startLoc,
                            @NotNull FishingLiquidType liquidType) {
        super(floatHookTask);
        this.fishHook = floatHookTask.getFishHook();
        this.liquidType = liquidType;
        this.startLoc = startLoc.clone();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(ctx -> this.currentJumpIndex < this.totalJumps)
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        final Location hookLoc = this.fishHook.getLocation();
        this.totalJumps = this.computeJumpCount(hookLoc);
        this.jumpTargets = this.prepareJumpTargets(hookLoc);
        this.currentJumpIndex = 0;
        this.currentPhaseTick = 0;

        final World world = this.startLoc.getWorld();
        if (world != null) {
            this.spawnEmergeBurst(world, this.startLoc);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Path Calculation
    // ─────────────────────────────────────────────────────────────────────────────

    private int computeJumpCount(@NotNull Location hook) {
        final double dist = Math.hypot(
                hook.getX() - this.startLoc.getX(),
                hook.getZ() - this.startLoc.getZ()
        );
        if (dist < 1.5) return 1;
        if (dist < 3.0) return 2;
        if (dist < 5.0) return 3;
        return 4;
    }

    private @NotNull List<Location> prepareJumpTargets(@NotNull Location hook) {
        final List<Location> targets = new ArrayList<>();
        final double dx = hook.getX() - this.startLoc.getX();
        final double dz = hook.getZ() - this.startLoc.getZ();
        final double len = Math.hypot(dx, dz);

        for (int i = 0; i < this.totalJumps; i++) {
            final boolean isFinal = (i == this.totalJumps - 1);
            if (isFinal) {
                targets.add(hook.clone());
                continue;
            }

            final double t = (double) (i + 1) / this.totalJumps;
            final double baseX = this.startLoc.getX() + dx * t;
            final double baseZ = this.startLoc.getZ() + dz * t;

            // Alternating side offset for natural zigzag
            final double sideDir = (i % 2 == 0) ? 1.0 : -1.0;
            final double sideStrength = 0.3 + RANDOM.nextDouble() * 0.5;
            final double perpX = len > 0.01 ? (-dz / len) * sideDir * sideStrength : 0;
            final double perpZ = len > 0.01 ? (dx / len) * sideDir * sideStrength : 0;

            targets.add(new Location(
                    this.startLoc.getWorld(),
                    baseX + perpX,
                    this.startLoc.getY(),
                    baseZ + perpZ
            ));
        }
        return targets;
    }

    private @NotNull Location interpolateArc(@NotNull Location from, @NotNull Location to, float progress) {
        final double dx = to.getX() - from.getX();
        final double dz = to.getZ() - from.getZ();
        final double distXZ = Math.hypot(dx, dz);

        // Arc height scales with distance, capped for aesthetics
        final double arcHeight = Math.min(1.2, 0.4 + distXZ * 0.2);

        final double x = from.getX() + dx * progress;
        final double z = from.getZ() + dz * progress;

        // Parabolic arc: peaks at progress=0.5
        final double yArc = arcHeight * 4.0 * progress * (1.0 - progress);
        final double y = from.getY() + yArc;

        // Subtle body wiggle during flight
        final double wiggle = Math.sin(progress * Math.PI * 2.5) * 0.08;
        final double nx = distXZ > 0.01 ? -dz / distXZ : 0;
        final double nz = distXZ > 0.01 ? dx / distXZ : 0;

        return new Location(from.getWorld(), x + nx * wiggle, y, z + nz * wiggle);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Easing & Color Utilities
    // ─────────────────────────────────────────────────────────────────────────────

    private float easeOutQuad(float t) {
        return 1 - (1 - t) * (1 - t);
    }

    private float easeInOutQuad(float t) {
        return t < 0.5f ? 2 * t * t : 1 - (float) Math.pow(-2 * t + 2, 2) / 2;
    }

    private @NotNull Color lerpColor(@NotNull Color a, @NotNull Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return Color.fromRGB(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t)
        );
    }

    private @NotNull Color getProgressColor(float progress) {
        final Color start = this.liquidType == FishingLiquidType.LAVA ? LAVA_COLOR_START : WATER_COLOR_START;
        final Color mid = this.liquidType == FishingLiquidType.LAVA ? LAVA_COLOR_MID : WATER_COLOR_MID;
        final Color end = this.liquidType == FishingLiquidType.LAVA ? LAVA_COLOR_END : WATER_COLOR_END;

        // Two-stage lerp: start→mid→end
        if (progress < 0.5f) {
            return this.lerpColor(start, mid, progress * 2f);
        }
        return this.lerpColor(mid, end, (progress - 0.5f) * 2f);
    }

    private @NotNull Particle.DustOptions createDust(float progress, float size) {
        final float variation = (RANDOM.nextFloat() - 0.5f) * 0.1f;
        final Color color = this.getProgressColor(Math.max(0f, Math.min(1f, progress + variation)));
        return new Particle.DustOptions(color, size);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Particle Effects
    // ─────────────────────────────────────────────────────────────────────────────

    private void spawnEmergeBurst(@NotNull World world, @NotNull Location loc) {
        final Location spawnLoc = loc.clone().add(0, 0.2, 0);

        if (this.liquidType == FishingLiquidType.LAVA) {
            world.spawnParticle(Particle.LAVA, spawnLoc, 10, 0.3, 0.15, 0.3, 0);
            world.spawnParticle(Particle.SMOKE, spawnLoc, 6, 0.2, 0.1, 0.2, 0.03);
            world.spawnParticle(Particle.SMALL_FLAME, spawnLoc, 4, 0.15, 0.08, 0.15, 0.02);
            world.playSound(loc, Sound.BLOCK_LAVA_POP, 0.8f, 0.6f + RANDOM.nextFloat() * 0.2f);
            world.playSound(loc, Sound.BLOCK_LAVA_EXTINGUISH, 0.3f, 1.0f);
        } else {
            // Water: dramatic splash with colored mist
            for (int i = 0; i < 10; i++) {
                final Particle.DustOptions dust = this.createDust(0.2f + RANDOM.nextFloat() * 0.3f, 1.0f + RANDOM.nextFloat() * 0.5f);
                world.spawnParticle(Particle.DUST, spawnLoc, 1, 0.3, 0.15, 0.3, 0, dust);
            }
            world.spawnParticle(Particle.SPLASH, spawnLoc, 15, 0.25, 0.1, 0.25, 0.1);
            world.spawnParticle(Particle.BUBBLE_POP, spawnLoc, 6, 0.2, 0.08, 0.2, 0.02);
            world.playSound(loc, Sound.ENTITY_DOLPHIN_JUMP, 0.7f, 0.9f + RANDOM.nextFloat() * 0.2f);
            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 0.5f, 1.2f);
        }
    }

    private void spawnBodyTrail(@NotNull World world, @NotNull Location pos, float progress) {
        if (this.liquidType == FishingLiquidType.LAVA) {
            // Ember trail behind the creature
            world.spawnParticle(Particle.SMALL_FLAME, pos, 1, 0.02, 0.02, 0.02, 0.01);
            if (RANDOM.nextFloat() < 0.4f) {
                world.spawnParticle(Particle.SMOKE, pos, 1, 0.03, 0.02, 0.03, 0.008);
            }
        } else {
            // Water droplets trailing off the body
            final Particle.DustOptions dust = this.createDust(progress, 0.5f + 0.3f * progress);
            world.spawnParticle(Particle.DUST, pos, 1, 0.03, 0.02, 0.03, 0, dust);

            if (RANDOM.nextFloat() < 0.3f) {
                world.spawnParticle(Particle.FALLING_WATER, pos, 1, 0.05, 0.02, 0.05, 0);
            }
        }
    }

    private void spawnLavaAirborneAccents(@NotNull World world, @NotNull Location pos, float progress) {
        // Dripping lava/magma effect
        if (RANDOM.nextFloat() < 0.25f) {
            world.spawnParticle(Particle.DRIPPING_LAVA, pos.clone().subtract(0, 0.1, 0), 1, 0.06, 0.02, 0.06, 0);
        }

        // Heat shimmer around the creature
        world.spawnParticle(Particle.SMOKE, pos, 1, 0.08, 0.04, 0.08, 0.005);

        // Occasional crackle sound
        if (RANDOM.nextFloat() < 0.15f) {
            world.playSound(pos, Sound.BLOCK_FIRE_AMBIENT, 0.25f, 1.5f + RANDOM.nextFloat() * 0.3f);
        }
    }

    private void spawnWaterAirborneAccents(@NotNull World world, @NotNull Location pos, float progress) {
        // Mist cloud around the fish
        for (int i = 0; i < 2; i++) {
            final Particle.DustOptions dust = this.createDust(progress + RANDOM.nextFloat() * 0.2f, 0.6f + RANDOM.nextFloat() * 0.3f);
            world.spawnParticle(Particle.DUST, pos, 1, 0.1, 0.06, 0.1, 0, dust);
        }

        // Water droplets spraying off
        if (RANDOM.nextFloat() < 0.4f) {
            world.spawnParticle(Particle.RAIN, pos, 1, 0.08, 0.04, 0.08, 0);
        }
    }

    private void spawnApexGlint(@NotNull World world, @NotNull Location pos) {
        // Brief glint at the peak of the jump - "fish scales catching light"
        if (this.liquidType == FishingLiquidType.LAVA) {
            world.spawnParticle(Particle.FLAME, pos, 1, 0.01, 0.01, 0.01, 0.005);
        } else {
            world.spawnParticle(Particle.END_ROD, pos, 1, 0.02, 0.02, 0.02, 0.002);
        }
    }

    private void spawnSplashEffect(@NotNull World world, @NotNull Location loc) {
        final Location splashLoc = loc.clone().add(0, 0.1, 0);
        final boolean isFinalJump = this.currentJumpIndex == this.totalJumps - 1;
        final float intensity = isFinalJump ? 1.3f : 1.0f;

        if (this.liquidType == FishingLiquidType.LAVA) {
            final int lavaCount = (int) (8 * intensity);
            world.spawnParticle(Particle.LAVA, splashLoc, lavaCount, 0.2, 0.08, 0.2, 0);
            world.spawnParticle(Particle.SMOKE, splashLoc, (int) (5 * intensity), 0.15, 0.06, 0.15, 0.02);

            if (isFinalJump) {
                world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, splashLoc, 2, 0.1, 0.05, 0.1, 0.01);
            }

            world.playSound(loc, Sound.BLOCK_LAVA_POP, 0.6f * intensity, 0.7f + RANDOM.nextFloat() * 0.3f);
            world.playSound(loc, Sound.ENTITY_GENERIC_SWIM, 0.4f * intensity, 0.5f + RANDOM.nextFloat() * 0.2f);
        } else {
            // Colored splash ring
            final int dustCount = (int) (8 * intensity);
            for (int i = 0; i < dustCount; i++) {
                final Particle.DustOptions dust = this.createDust(0.6f + RANDOM.nextFloat() * 0.3f, 0.9f + RANDOM.nextFloat() * 0.4f);
                world.spawnParticle(Particle.DUST, splashLoc, 1, 0.2, 0.08, 0.2, 0, dust);
            }

            world.spawnParticle(Particle.SPLASH, splashLoc, (int) (12 * intensity), 0.2, 0.05, 0.2, 0.08);
            world.spawnParticle(Particle.BUBBLE_POP, splashLoc, (int) (4 * intensity), 0.12, 0.04, 0.12, 0.02);

            if (isFinalJump) {
                world.spawnParticle(Particle.BUBBLE_COLUMN_UP, splashLoc, 3, 0.08, 0.02, 0.08, 0.01);
            }

            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 0.5f * intensity, 1.0f + RANDOM.nextFloat() * 0.3f);
            world.playSound(loc, Sound.ENTITY_DOLPHIN_SPLASH, 0.4f * intensity, 1.1f + RANDOM.nextFloat() * 0.2f);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Add this field for trail history
    // ─────────────────────────────────────────────────────────────────────────────
    private final @NotNull List<Location> arcTrailHistory = new ArrayList<>();
    private static final int TRAIL_LENGTH = 6;

    // ─────────────────────────────────────────────────────────────────────────────
    // Replace spawnAirborneEffects with this version
    // ─────────────────────────────────────────────────────────────────────────────
    private void spawnAirborneEffects(@NotNull World world, @NotNull Location pos, float progress, int tick) {
        // Exit splash on first tick of jump (fish leaving the liquid)
        if (tick == 0) {
            final Location from = this.currentJumpIndex == 0
                    ? this.startLoc
                    : this.jumpTargets.get(this.currentJumpIndex - 1);
            this.spawnExitSplash(world, from);
        }

        // ═══════════════════════════════════════════════════════════════════════
        // ARC TRAIL - The visible line following the jump
        // ═══════════════════════════════════════════════════════════════════════
        this.updateTrailHistory(pos.clone());
        this.spawnArcTrail(world, progress);

        // Main body glow at current position
        this.spawnBodyGlow(world, pos, progress);

        // Additional accents at intervals
        if (tick % 2 == 0) {
            if (this.liquidType == FishingLiquidType.LAVA) {
                this.spawnLavaAirborneAccents(world, pos, progress);
            } else {
                this.spawnWaterAirborneAccents(world, pos, progress);
            }
        }

        // Apex glint
        if (progress > 0.4f && progress < 0.6f && tick % 3 == 0) {
            this.spawnApexGlint(world, pos);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Trail History Management
    // ─────────────────────────────────────────────────────────────────────────────
    private void updateTrailHistory(@NotNull Location pos) {
        this.arcTrailHistory.add(pos);
        while (this.arcTrailHistory.size() > TRAIL_LENGTH) {
            this.arcTrailHistory.remove(0);
        }
    }

    private void clearTrailHistory() {
        this.arcTrailHistory.clear();
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Arc Trail - Draws the visible line behind the fish
    // ─────────────────────────────────────────────────────────────────────────────
    private void spawnArcTrail(@NotNull World world, float progress) {
        final int historySize = this.arcTrailHistory.size();
        if (historySize < 2) return;

        for (int i = 0; i < historySize; i++) {
            final Location trailPos = this.arcTrailHistory.get(i);
            final float trailFade = (float) i / historySize; // 0 = oldest (faint), 1 = newest (bright)
            final float size = 0.4f + 0.8f * trailFade;      // Grows toward the fish

            if (this.liquidType == FishingLiquidType.LAVA) {
                // Ember trail line
                if (trailFade > 0.3f) {
                    world.spawnParticle(Particle.SMALL_FLAME, trailPos, 1, 0.01, 0.01, 0.01, 0.002);
                }
                // Smoke backbone of the trail
                final Particle.DustOptions dust = new Particle.DustOptions(
                        this.lerpColor(LAVA_COLOR_START, LAVA_COLOR_END, trailFade),
                        size
                );
                world.spawnParticle(Particle.DUST, trailPos, 1, 0.01, 0.01, 0.01, 0, dust);
            } else {
                // Water: colored dust trail
                final Particle.DustOptions dust = new Particle.DustOptions(
                        this.lerpColor(WATER_COLOR_START, WATER_COLOR_END, trailFade),
                        size
                );
                world.spawnParticle(Particle.DUST, trailPos, 1, 0.015, 0.015, 0.015, 0, dust);

                // Faint water mist along the trail
                if (i % 2 == 0 && trailFade > 0.5f) {
                    world.spawnParticle(Particle.CLOUD, trailPos, 1, 0.02, 0.02, 0.02, 0.001);
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Body Glow - Bright point at the fish's current position
    // ─────────────────────────────────────────────────────────────────────────────
    private void spawnBodyGlow(@NotNull World world, @NotNull Location pos, float progress) {
        if (this.liquidType == FishingLiquidType.LAVA) {
            // Bright molten core
            world.spawnParticle(Particle.FLAME, pos, 1, 0.02, 0.02, 0.02, 0.005);
            world.spawnParticle(Particle.SMALL_FLAME, pos, 2, 0.04, 0.03, 0.04, 0.01);

            final Particle.DustOptions coreDust = new Particle.DustOptions(LAVA_COLOR_END, 1.4f);
            world.spawnParticle(Particle.DUST, pos, 2, 0.03, 0.03, 0.03, 0, coreDust);
        } else {
            // Bright water droplet core
            for (int i = 0; i < 3; i++) {
                final Particle.DustOptions dust = this.createDust(0.8f + RANDOM.nextFloat() * 0.2f, 1.0f + RANDOM.nextFloat() * 0.3f);
                world.spawnParticle(Particle.DUST, pos, 1, 0.04, 0.03, 0.04, 0, dust);
            }

            // Bright white core highlight
            final Particle.DustOptions highlight = new Particle.DustOptions(WATER_COLOR_END, 0.8f);
            world.spawnParticle(Particle.DUST, pos, 1, 0.01, 0.01, 0.01, 0, highlight);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Exit Splash - When fish LEAVES the liquid (jump start)
    // ─────────────────────────────────────────────────────────────────────────────
    private void spawnExitSplash(@NotNull World world, @NotNull Location loc) {
        final Location splashLoc = loc.clone().add(0, 0.15, 0);

        if (this.liquidType == FishingLiquidType.LAVA) {
            // Lava spraying upward as fish bursts out
            world.spawnParticle(Particle.LAVA, splashLoc, 6, 0.15, 0.1, 0.15, 0);
            world.spawnParticle(Particle.SMOKE, splashLoc, 4, 0.12, 0.08, 0.12, 0.03);
            world.spawnParticle(Particle.SMALL_FLAME, splashLoc, 3, 0.1, 0.06, 0.1, 0.02);

            world.playSound(loc, Sound.BLOCK_LAVA_POP, 0.5f, 1.0f + RANDOM.nextFloat() * 0.3f);
        } else {
            // Water spray upward
            for (int i = 0; i < 6; i++) {
                final Particle.DustOptions dust = this.createDust(0.4f + RANDOM.nextFloat() * 0.3f, 0.8f + RANDOM.nextFloat() * 0.4f);
                world.spawnParticle(Particle.DUST, splashLoc, 1, 0.15, 0.1, 0.15, 0, dust);
            }
            world.spawnParticle(Particle.SPLASH, splashLoc, 10, 0.15, 0.08, 0.15, 0.1);
            world.spawnParticle(Particle.BUBBLE_POP, splashLoc, 4, 0.1, 0.05, 0.1, 0.02);

            world.playSound(loc, Sound.ENTITY_DOLPHIN_JUMP, 0.5f, 1.0f + RANDOM.nextFloat() * 0.2f);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Entry Splash - When fish ENTERS the liquid (landing) - Enhanced version
    // ─────────────────────────────────────────────────────────────────────────────
    private void spawnEntrySplash(@NotNull World world, @NotNull Location loc) {
        final Location splashLoc = loc.clone().add(0, 0.1, 0);
        final boolean isFinalJump = this.currentJumpIndex == this.totalJumps - 1;
        final float intensity = isFinalJump ? 1.4f : 1.0f;

        if (this.liquidType == FishingLiquidType.LAVA) {
            // Heavy impact into lava
            world.spawnParticle(Particle.LAVA, splashLoc, (int) (10 * intensity), 0.25, 0.1, 0.25, 0);
            world.spawnParticle(Particle.SMOKE, splashLoc, (int) (6 * intensity), 0.2, 0.08, 0.2, 0.025);
            world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, splashLoc, (int) (2 * intensity), 0.12, 0.05, 0.12, 0.008);

            // Ring of embers spreading outward
            for (int i = 0; i < (int) (4 * intensity); i++) {
                final double angle = RANDOM.nextDouble() * Math.PI * 2;
                final double dist = 0.2 + RANDOM.nextDouble() * 0.15;
                final Location emberLoc = splashLoc.clone().add(Math.cos(angle) * dist, 0, Math.sin(angle) * dist);
                world.spawnParticle(Particle.SMALL_FLAME, emberLoc, 1, 0.02, 0.04, 0.02, 0.015);
            }

            world.playSound(loc, Sound.BLOCK_LAVA_POP, 0.7f * intensity, 0.6f + RANDOM.nextFloat() * 0.2f);
            world.playSound(loc, Sound.ENTITY_GENERIC_SPLASH, 0.5f * intensity, 0.5f);
        } else {
            // Heavy splash into water
            final int dustCount = (int) (10 * intensity);
            for (int i = 0; i < dustCount; i++) {
                final Particle.DustOptions dust = this.createDust(0.5f + RANDOM.nextFloat() * 0.4f, 0.9f + RANDOM.nextFloat() * 0.5f);
                world.spawnParticle(Particle.DUST, splashLoc, 1, 0.25, 0.12, 0.25, 0, dust);
            }

            world.spawnParticle(Particle.SPLASH, splashLoc, (int) (18 * intensity), 0.25, 0.08, 0.25, 0.12);
            world.spawnParticle(Particle.BUBBLE_POP, splashLoc, (int) (6 * intensity), 0.15, 0.05, 0.15, 0.03);
            world.spawnParticle(Particle.BUBBLE_COLUMN_UP, splashLoc, (int) (4 * intensity), 0.1, 0.03, 0.1, 0.015);

            // Water droplets flying outward
            for (int i = 0; i < (int) (3 * intensity); i++) {
                final double angle = RANDOM.nextDouble() * Math.PI * 2;
                final double dist = 0.15 + RANDOM.nextDouble() * 0.2;
                final Location dropLoc = splashLoc.clone().add(Math.cos(angle) * dist, 0.1, Math.sin(angle) * dist);
                world.spawnParticle(Particle.FALLING_WATER, dropLoc, 1, 0.03, 0.02, 0.03, 0);
            }

            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 0.6f * intensity, 0.9f + RANDOM.nextFloat() * 0.2f);
            world.playSound(loc, Sound.ENTITY_DOLPHIN_SPLASH, 0.5f * intensity, 1.0f + RANDOM.nextFloat() * 0.3f);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Update spawnSubmergedEffects to trigger entry splash and clear trail
    // ─────────────────────────────────────────────────────────────────────────────
    private void spawnSubmergedEffects(@NotNull World world, @NotNull Location pos, int submergeTick) {
        // Entry splash on first submerge tick (fish crashing into liquid)
        if (submergeTick == 0) {
            final Location landingLoc = this.jumpTargets.get(this.currentJumpIndex);
            this.spawnEntrySplash(world, landingLoc);
            this.clearTrailHistory(); // Clear the arc trail once submerged
        }

        // Fish gliding underwater between jumps - subtle presence
        if (submergeTick % 2 != 0) return;

        if (this.liquidType == FishingLiquidType.LAVA) {
            // Faint glow moving under the surface
            world.spawnParticle(Particle.SMOKE, pos, 1, 0.06, 0.02, 0.06, 0.003);
            if (RANDOM.nextFloat() < 0.3f) {
                world.spawnParticle(Particle.SMALL_FLAME, pos, 1, 0.04, 0.02, 0.04, 0.005);
            }
        } else {
            // Bubble trail and subtle color
            world.spawnParticle(Particle.BUBBLE, pos, 2, 0.08, 0.03, 0.08, 0.01);

            final Particle.DustOptions dust = this.createDust(0.5f, 0.4f);
            world.spawnParticle(Particle.DUST, pos, 1, 0.06, 0.02, 0.06, 0, dust);
        }

        // Occasional underwater movement sound
        if (submergeTick == 3 && RANDOM.nextFloat() < 0.5f) {
            final float volume = 0.2f;
            if (this.liquidType == FishingLiquidType.LAVA) {
                world.playSound(pos, Sound.BLOCK_LAVA_AMBIENT, volume, 1.2f);
            } else {
                world.playSound(pos, Sound.ENTITY_FISH_SWIM, volume, 1.0f + RANDOM.nextFloat() * 0.3f);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Updated execute method - cleaner phase handling
    // ─────────────────────────────────────────────────────────────────────────────
    @Override
    public void execute(@NotNull TaskContext ctx) {
        final World world = this.fishHook.getWorld();
        final Location from = this.currentJumpIndex == 0
                ? this.startLoc
                : this.jumpTargets.get(this.currentJumpIndex - 1);
        final Location to = this.jumpTargets.get(this.currentJumpIndex);

        final int phaseTick = this.currentPhaseTick;
        final boolean isAirborne = phaseTick < JUMP_DURATION_TICKS;

        if (isAirborne) {
            final float jumpProgress = this.easeOutQuad(phaseTick / (float) JUMP_DURATION_TICKS);
            final Location pos = this.interpolateArc(from, to, jumpProgress);
            this.spawnAirborneEffects(world, pos, jumpProgress, phaseTick);
        } else {
            final int submergeTick = phaseTick - JUMP_DURATION_TICKS;
            final Location submergedPos = to.clone().subtract(0, 0.35, 0);
            this.spawnSubmergedEffects(world, submergedPos, submergeTick);
        }

        this.currentPhaseTick++;

        if (this.currentPhaseTick >= TOTAL_PHASE_TICKS) {
            this.currentJumpIndex++;
            this.currentPhaseTick = 0;
        }
    }
}