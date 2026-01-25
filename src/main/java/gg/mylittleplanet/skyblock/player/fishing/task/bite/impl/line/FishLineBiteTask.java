package gg.mylittleplanet.skyblock.player.fishing.task.bite.impl.line;

import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteTasks.FishType;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.FishHook;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class FishLineBiteTask extends FishingBiteTask {
    private static final Random RANDOM = new Random();

    private final @NotNull FishHook fishHook;
    private final @NotNull Location[] pathPoints;
    private final @NotNull FishLineParticles particles;
    private final int durationTicks;

    public FishLineBiteTask(@NotNull FishingFloatHookTask floatHookTask,
                            @NotNull FishHook fishHook,
                            @NotNull Location startLoc,
                            @NotNull FishType fishType) {
        super(floatHookTask);
        this.fishHook = fishHook;
        @NotNull Location startLoc1 = startLoc.clone();
        this.durationTicks = 40 + RANDOM.nextInt(20);
        this.pathPoints = FishLinePath.createCurve(startLoc1, fishHook.getLocation());
        this.particles = new FishLineParticles(fishType);

        final World world = startLoc1.getWorld();
        if (world != null) this.particles.spawnStartBurst(world, startLoc1);

        System.out.println("[" + fishType + "] LINE bite started, duration=" + this.durationTicks);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(this.fishHook::isValid)
                .interval(1L)
                .duration((long) durationTicks)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext ctx) {
        final World world = this.fishHook.getWorld();

        final int tick = (int) ctx.getExecutionCount();
        final float progress = this.easeProgress(tick, this.durationTicks);
        final Location pos = FishLinePath.getPosition(this.pathPoints, this.fishHook.getLocation(), progress);
        FishLinePath.applyBob(pos, progress);

        this.particles.spawnTrail(world, pos, progress, tick);
    }

    private float easeProgress(final int tick, final int total) {
        final float t = tick / (float) total;
        return 0.3f * t * t + 0.7f * t;
    }
}
