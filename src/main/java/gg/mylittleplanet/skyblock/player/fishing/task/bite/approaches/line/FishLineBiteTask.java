package gg.mylittleplanet.skyblock.player.fishing.task.bite.approaches.line;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.FishHook;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class FishLineBiteTask extends FishingBiteTask {

    private static final Random RANDOM = new Random();

    // Water colors: deep blue -> cyan -> white
    private static final Color WATER_COLOR_START = Color.fromRGB(30, 90, 180);
    private static final Color WATER_COLOR_END = Color.fromRGB(180, 240, 255);

    // Lava colors: deep red -> orange -> bright yellow
    private static final Color LAVA_COLOR_START = Color.fromRGB(180, 5, 0);
    private static final Color LAVA_COLOR_END = Color.fromRGB(219, 120, 0);

    private final @NotNull FishHook fishHook;
    private final @NotNull FishingLiquidType liquidType;
    private final @NotNull Location startLocation;
    private final int durationTicks;

    private final double curveOffsetX;
    private final double curveOffsetZ;

    public FishLineBiteTask(@NotNull FishingFloatHookTask floatHookTask,
                            @NotNull Location startLoc,
                            @NotNull FishingLiquidType liquidType) {
        super(floatHookTask);
        this.fishHook = floatHookTask.getFishHook();
        this.liquidType = liquidType;
        this.startLocation = startLoc.clone();
        this.durationTicks = 50 + RANDOM.nextInt(30);

        final double dx = this.fishHook.getLocation().getX() - startLoc.getX();
        final double dz = this.fishHook.getLocation().getZ() - startLoc.getZ();
        final double len = Math.hypot(dx, dz);
        final double perpX = len > 0.01 ? -dz / len : 0;
        final double perpZ = len > 0.01 ? dx / len : 0;
        final double curveMagnitude = Math.min(1.2, 0.3 + len * 0.15) * (RANDOM.nextBoolean() ? 1 : -1);
        this.curveOffsetX = perpX * curveMagnitude;
        this.curveOffsetZ = perpZ * curveMagnitude;

        final World world = startLoc.getWorld();
        if (world != null) {
            this.spawnStartBurst(world, startLoc);
        }
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .duration((long) this.durationTicks)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext ctx) {
        final World world = this.fishHook.getWorld();
        final int tick = (int) ctx.getExecutionCount();
        final float progress = this.easeInOut(tick / (float) this.durationTicks);

        final Location hookLoc = this.fishHook.getLocation();
        final Location pos = this.getPositionOnCurve(hookLoc, progress);

        this.spawnTrailParticles(world, pos, progress, tick);

        if (progress > 0.85f) {
            this.spawnApproachEffect(world, hookLoc, tick);
        }
    }

    private @NotNull Location getPositionOnCurve(@NotNull Location end, float t) {
        final double startX = this.startLocation.getX();
        final double startZ = this.startLocation.getZ();
        final double endX = end.getX();
        final double endZ = end.getZ();

        final double midX = (startX + endX) / 2 + this.curveOffsetX;
        final double midZ = (startZ + endZ) / 2 + this.curveOffsetZ;

        final double oneMinusT = 1 - t;
        final double x = oneMinusT * oneMinusT * startX + 2 * oneMinusT * t * midX + t * t * endX;
        final double z = oneMinusT * oneMinusT * startZ + 2 * oneMinusT * t * midZ + t * t * endZ;

        final double surfaceY = this.startLocation.getY() + 0.3;

        return new Location(end.getWorld(), x, surfaceY, z);
    }

    private float easeInOut(float t) {
        return t < 0.5f
                ? 2 * t * t
                : 1 - (float) Math.pow(-2 * t + 2, 2) / 2;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Color Utilities
    // ─────────────────────────────────────────────────────────────────────────────
    private static int clampChannel(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private @NotNull Color lerpColor(@NotNull Color a, @NotNull Color b, float t) {
        final float tt = Math.max(0f, Math.min(1f, t)); // ensure t in [0,1]
        int r = Math.round(a.getRed() + (b.getRed() - a.getRed()) * tt);
        int g = Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * tt);
        int bl = Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * tt);
        return Color.fromRGB(clampChannel(r), clampChannel(g), clampChannel(bl));
    }

    private @NotNull Particle.DustOptions createDust(float progress, float sizeMultiplier) {
        final Color start = this.liquidType == FishingLiquidType.LAVA ? LAVA_COLOR_START : WATER_COLOR_START;
        final Color end = this.liquidType == FishingLiquidType.LAVA ? LAVA_COLOR_END : WATER_COLOR_END;

        // Add slight color variation for organic feel
        final float rawColorProgress = progress + (RANDOM.nextFloat() - 0.5f) * 0.15f;
        final float colorProgress = Math.max(0f, Math.min(1f, rawColorProgress)); // clamp [0,1]
        final Color color = this.lerpColor(start, end, colorProgress);

        // Size grows slightly as it approaches hook
        final float size = (0.6f + 0.6f * progress) * sizeMultiplier;

        return new Particle.DustOptions(color, size);
    }


    // ─────────────────────────────────────────────────────────────────────────────
    // Particle Effects
    // ─────────────────────────────────────────────────────────────────────────────

    private void spawnTrailParticles(@NotNull World world, @NotNull Location pos, float progress, int tick) {
        this.spawnTrailLine(world, pos, progress);

        if (tick % 3 != 0) return;

        if (this.liquidType == FishingLiquidType.LAVA) {
            this.spawnLavaTrail(world, pos, progress, tick);
        } else {
            this.spawnWaterTrail(world, pos, progress, tick);
        }

        if (tick % 15 == 0) {
            this.playAmbientSound(world, pos, progress);
        }
    }

    private void spawnLavaTrail(@NotNull World world, @NotNull Location pos, float progress, int tick) {
        // Calculate movement direction for directional particles
        final Location hookLoc = this.fishHook.getLocation();
        final double dirX = (hookLoc.getX() - pos.getX());
        final double dirZ = (hookLoc.getZ() - pos.getZ());
        final double len = Math.hypot(dirX, dirZ);
        final double normX = len > 0.01 ? dirX / len : 0;
        final double normZ = len > 0.01 ? dirZ / len : 0;

        // ── Core: Subtle disturbance bubbles rising from the "wake" ──
        if (tick % 2 == 0) {
            // Spawn slightly behind current position for trail effect
            final Location trailPos = pos.clone().subtract(normX * 0.15, 0, normZ * 0.15);
            world.spawnParticle(Particle.LAVA, trailPos, 1, 0.08, 0.02, 0.08, 0);
        }

        // ── Smoke wisps that drift upward - sells the "heat" ──
        if (tick % 4 == 0) {
            world.spawnParticle(Particle.SMOKE, pos.clone().add(0, 0.1, 0), 1, 0.03, 0.01, 0.03, 0.015);
        }

        // ── Occasional bright spark for visual interest ──
        if (RANDOM.nextFloat() < 0.08f) {
            world.spawnParticle(Particle.SMALL_FLAME, pos, 1, 0.02, 0.03, 0.02, 0.02);
        }

        // ── Sizzle sound occasionally - not just ambient ──
        if (RANDOM.nextFloat() < 0.06f) {
            world.playSound(pos, Sound.BLOCK_LAVA_POP, 0.3f, 1.2f + RANDOM.nextFloat() * 0.5f);
        }
    }

    private void spawnWaterTrail(@NotNull World world, @NotNull Location pos, float progress, int tick) {
        // Dust is primary for water
        final int dustCount = 2 + (int) (4 * progress);
        for (int i = 0; i < dustCount; i++) {
            final Particle.DustOptions dust = this.createDust(progress, 0.8f + RANDOM.nextFloat() * 0.4f);
            world.spawnParticle(Particle.DUST, pos, 1, 0.08, 0.03, 0.08, 0, dust);
        }

        if (tick % 2 == 0) {
            world.spawnParticle(Particle.FISHING, pos, 1, 0.06, 0.01, 0.06, 0);
        }

        if (RANDOM.nextFloat() < 0.25f) {
            world.spawnParticle(Particle.BUBBLE_POP, pos, 1, 0.04, 0.02, 0.04, 0.003);
        }
    }

    private void spawnApproachEffect(@NotNull World world, @NotNull Location hookLoc, int tick) {
        if (tick % 5 != 0) return;

        final Location effectLoc = hookLoc.clone().add(0, 0.15, 0);

        if (this.liquidType == FishingLiquidType.LAVA) {
            // Bubbling at the hook - something is about to surface
            world.spawnParticle(Particle.LAVA, effectLoc, 2, 0.06, 0.02, 0.06, 0);
            world.spawnParticle(Particle.SMOKE, effectLoc, 1, 0.04, 0.02, 0.04, 0.01);

            // Anticipation sound
            if (RANDOM.nextFloat() < 0.4f) {
                world.playSound(effectLoc, Sound.BLOCK_LAVA_POP, 0.4f, 0.8f + RANDOM.nextFloat() * 0.3f);
            }
        } else {
            for (int i = 0; i < 3; i++) {
                final Particle.DustOptions dust = this.createDust(0.9f + RANDOM.nextFloat() * 0.1f, 1.0f);
                world.spawnParticle(Particle.DUST, effectLoc, 1, 0.12, 0.04, 0.12, 0, dust);
            }
            world.spawnParticle(Particle.BUBBLE_COLUMN_UP, effectLoc, 1, 0.08, 0.03, 0.08, 0.015);
        }
    }

    private void spawnStartBurst(@NotNull World world, @NotNull Location loc) {
        final Location spawnLoc = loc.clone().add(0, 0.15, 0);

        if (this.liquidType == FishingLiquidType.LAVA) {
            // Something surfaced and dove back down
            world.spawnParticle(Particle.LAVA, spawnLoc, 8, 0.25, 0.08, 0.25, 0);
            world.spawnParticle(Particle.SMOKE, spawnLoc, 6, 0.2, 0.12, 0.2, 0.02);
            world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, spawnLoc, 2, 0.1, 0.05, 0.1, 0.01);

            world.playSound(loc, Sound.BLOCK_LAVA_POP, 0.9f, 0.5f + RANDOM.nextFloat() * 0.2f);
            world.playSound(loc, Sound.BLOCK_LAVA_EXTINGUISH, 0.4f, 0.8f);
        } else {
            for (int i = 0; i < 8; i++) {
                final Particle.DustOptions dust = this.createDust(0.3f + RANDOM.nextFloat() * 0.4f, 1.2f);
                world.spawnParticle(Particle.DUST, spawnLoc, 1, 0.25, 0.1, 0.25, 0, dust);
            }
            world.spawnParticle(Particle.SPLASH, spawnLoc, 12, 0.25, 0.05, 0.25, 0);
            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 0.5f, 1.1f + RANDOM.nextFloat() * 0.2f);
        }
    }

    /**
     * Spawns a continuous, subtle particle line for visual tracking.
     * Runs every tick for smooth trail appearance.
     */
    private void spawnTrailLine(@NotNull World world, @NotNull Location pos, float progress) {
        if (this.liquidType == FishingLiquidType.LAVA) {
            // Thin smoke wisp - very tight spread for "line" effect
            world.spawnParticle(
                    Particle.SMOKE,
                    pos.clone().add(0, 0.05, 0),
                    1,                    // just 1 particle
                    0.015, 0.01, 0.015,   // very tight spread
                    0.005                 // minimal velocity - drifts gently
            );

            // Occasional ember along the line for warmth
            if (RANDOM.nextFloat() < 0.15f) {
                world.spawnParticle(Particle.SMALL_FLAME, pos, 1, 0.01, 0.02, 0.01, 0.008);
            }
        } else {
            // Water: faint dust mist line
            final Particle.DustOptions dust = new Particle.DustOptions(
                    this.lerpColor(WATER_COLOR_START, WATER_COLOR_END, progress),
                    0.4f + 0.2f * progress  // small, grows slightly
            );
            world.spawnParticle(
                    Particle.DUST,
                    pos.clone().add(0, 0.03, 0),
                    1,
                    0.02, 0.01, 0.02,
                    0,
                    dust
            );
        }
    }

    private void playAmbientSound(@NotNull World world, @NotNull Location pos, float progress) {
        final float volume = 0.15f + 0.2f * progress;

        if (this.liquidType == FishingLiquidType.LAVA) {
            world.playSound(pos, Sound.BLOCK_LAVA_AMBIENT, volume, 1.0f + RANDOM.nextFloat() * 0.2f);
        } else {
            world.playSound(pos, Sound.BLOCK_WATER_AMBIENT, volume, 0.9f + RANDOM.nextFloat() * 0.3f);
        }
    }
}