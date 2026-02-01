package gg.mylittleplanet.skyblock.player.fishing.task.bite.approaches.line;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.FishHook;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class FishLineBiteTask extends FishingBiteTask {

    private static final Random RANDOM = new Random();

    private final @NotNull FishHook fishHook;
    private final @NotNull FishingLiquidType liquidType;
    private final @NotNull Location startLocation;
    private final int durationTicks;

    // Curve offset for smooth arc (randomized once at start)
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

        // Pre-calculate a gentle perpendicular curve offset
        final double dx = this.fishHook.getLocation().getX() - startLoc.getX();
        final double dz = this.fishHook.getLocation().getZ() - startLoc.getZ();
        final double len = Math.hypot(dx, dz);
        final double perpX = len > 0.01 ? -dz / len : 0;
        final double perpZ = len > 0.01 ? dx / len : 0;
        final double curveMagnitude = Math.min(1.2, 0.3 + len * 0.15) * (RANDOM.nextBoolean() ? 1 : -1);
        this.curveOffsetX = perpX * curveMagnitude;
        this.curveOffsetZ = perpZ * curveMagnitude;

        // Initial burst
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

        // Anticipation effect near the hook
        if (progress > 0.85f) {
            this.spawnApproachEffect(world, hookLoc, tick);
        }
    }

    private @NotNull Location getPositionOnCurve(@NotNull Location end, float t) {
        final double startX = this.startLocation.getX();
        final double startZ = this.startLocation.getZ();
        final double endX = end.getX();
        final double endZ = end.getZ();

        // Quadratic bezier with single control point
        // Control point is at midpoint + perpendicular offset
        final double midX = (startX + endX) / 2 + this.curveOffsetX;
        final double midZ = (startZ + endZ) / 2 + this.curveOffsetZ;

        // Quadratic bezier formula: (1-t)²·P0 + 2(1-t)t·P1 + t²·P2
        final double oneMinusT = 1 - t;
        final double x = oneMinusT * oneMinusT * startX + 2 * oneMinusT * t * midX + t * t * endX;
        final double z = oneMinusT * oneMinusT * startZ + 2 * oneMinusT * t * midZ + t * t * endZ;

        // KEY FIX: Spawn particles ABOVE the liquid surface
        // Liquid surface is typically at blockY + 0.9, so we add offset to be visible
        final double surfaceY = this.startLocation.getY() + 0.5;
        final double y = surfaceY + Math.sin(t * Math.PI) * 0.05;

        return new Location(end.getWorld(), x, y, z);
    }

    private float easeInOut(float t) {
        // Smooth ease-in-out: starts slow, speeds up, slows at end
        return t < 0.5f
                ? 2 * t * t
                : 1 - (float) Math.pow(-2 * t + 2, 2) / 2;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Particle Effects
    // ─────────────────────────────────────────────────────────────────────────────

    private void spawnStartBurst(@NotNull World world, @NotNull Location loc) {
        if (this.liquidType == FishingLiquidType.LAVA) {
            world.spawnParticle(Particle.LAVA, loc, 6, 0.3, 0.1, 0.3, 0);
            world.spawnParticle(Particle.SMOKE, loc, 8, 0.25, 0.15, 0.25, 0.02);
            world.playSound(loc, Sound.BLOCK_LAVA_POP, 0.7f, 0.7f + RANDOM.nextFloat() * 0.3f);
        } else {
            world.spawnParticle(Particle.SPLASH, loc, 15, 0.3, 0.1, 0.3, 0);
            world.spawnParticle(Particle.BUBBLE_POP, loc, 6, 0.2, 0.1, 0.2, 0.01);
            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 0.5f, 1.1f + RANDOM.nextFloat() * 0.2f);
        }
    }

    private void spawnTrailParticles(@NotNull World world, @NotNull Location pos, float progress, int tick) {
        // Particle intensity increases as it approaches the hook
        final int baseCount = 1 + (int) (3 * progress);

        if (this.liquidType == FishingLiquidType.LAVA) {
            // Use SMALL_FLAME - stays in place, very visible against lava
            world.spawnParticle(Particle.SMALL_FLAME, pos, baseCount, 0.06, 0.03, 0.06, 0.005);

            // Smoke for contrast/visibility
            if (tick % 2 == 0) {
                world.spawnParticle(Particle.SMOKE, pos, 1, 0.08, 0.04, 0.08, 0.01);
            }

            // Occasional lava pop particle
            if (RANDOM.nextFloat() < 0.15f * progress) {
                world.spawnParticle(Particle.LAVA, pos, 1, 0.05, 0.02, 0.05, 0);
            }
        } else {
            // WATER_WAKE - the fishing "V" wake particle, perfect for this
            world.spawnParticle(Particle.FISHING, pos, baseCount + 1, 0.08, 0.02, 0.08, 0);

            // Subtle bubbles
            if (RANDOM.nextFloat() < 0.3f) {
                world.spawnParticle(Particle.BUBBLE_POP, pos, 1, 0.05, 0.02, 0.05, 0.005);
            }

            // Small splash accents
            if (RANDOM.nextFloat() < 0.2f * progress) {
                world.spawnParticle(Particle.SPLASH, pos, 1, 0.03, 0.01, 0.03, 0);
            }
        }

        // Ambient sound every ~15 ticks
        if (tick % 15 == 0) {
            this.playAmbientSound(world, pos, progress);
        }
    }

    private void spawnApproachEffect(@NotNull World world, @NotNull Location hookLoc, int tick) {
        if (tick % 4 != 0) return;

        final Location effectLoc = hookLoc.clone().add(0, -0.1, 0);

        if (this.liquidType == FishingLiquidType.LAVA) {
            world.spawnParticle(Particle.SMOKE, effectLoc, 2, 0.15, 0.05, 0.15, 0.01);
        } else {
            world.spawnParticle(Particle.BUBBLE_COLUMN_UP, effectLoc, 2, 0.1, 0.05, 0.1, 0.02);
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