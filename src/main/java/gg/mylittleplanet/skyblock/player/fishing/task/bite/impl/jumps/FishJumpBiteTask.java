package gg.mylittleplanet.skyblock.player.fishing.task.bite.impl.jumps;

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

import java.util.ArrayList;
import java.util.List;

/**
 * Dolphin-style fish jump bite - supports both LAVA and WATER variants:
 * - 1–4 low jumps depending on distance from startLoc to hook
 * - Each jump arcs toward the hook with some sideways variability
 * - Material-specific splash when hitting liquid between jumps
 */
public class FishJumpBiteTask extends FishingBiteTask {
    private final @NotNull FishHook fishHook;
    private final @NotNull FishType fishType;
    private final @NotNull Location startLoc;
    private @NotNull List<Location> jumpTargets;
    private final @NotNull FishJumpParticles particles;
    private int totalJumps;
    private int currentJumpIndex;
    private int currentPhaseTick;

    public FishJumpBiteTask(@NotNull FishingFloatHookTask floatHookTask,
                            @NotNull FishHook fishHook,
                            @NotNull Location startLoc,
                            @NotNull FishType fishType) {
        super(floatHookTask);
        this.fishHook = fishHook;
        this.fishType = fishType;
        this.startLoc = startLoc;
        this.particles = new FishJumpParticles(fishType);
        this.jumpTargets = new ArrayList<>();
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
        return this.fishHook.isValid();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        final World world = this.startLoc.getWorld();
        if (world != null) this.particles.spawnStartBurst(world, this.startLoc);

        this.totalJumps = FishJumpPath.computeJumpCount(this.startLoc, this.fishHook.getLocation());
        this.jumpTargets = FishJumpPath.prepareJumpTargets(this.startLoc, this.fishHook.getLocation(), this.totalJumps);
        this.currentJumpIndex = 0;
        this.currentPhaseTick = 0;

        System.out.println("[" + this.fishType + "] JUMP bite started, jumps=" + this.totalJumps);
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        if (this.currentJumpIndex >= this.totalJumps) {
            context.cancel();
            return;
        }

        final World world = this.fishHook.getWorld();
        final Location from = this.currentJumpIndex == 0 ? this.startLoc : this.jumpTargets.get(this.currentJumpIndex - 1);
        final Location to = this.jumpTargets.get(this.currentJumpIndex);
        final int phaseTick = this.currentPhaseTick++ % FishJumpPath.TOTAL_PHASE_TICKS;

        final Location pos = phaseTick < FishJumpPath.JUMP_DURATION_TICKS
                ? FishJumpPath.interpolateArc(from, to, phaseTick / (float) FishJumpPath.JUMP_DURATION_TICKS)
                : to.clone().subtract(0, 0.4, 0);

        if (phaseTick == FishJumpPath.JUMP_DURATION_TICKS) {
            this.particles.spawnSplash(world, to);
        }

        this.particles.spawnPhaseEffect(world, pos, phaseTick < FishJumpPath.JUMP_DURATION_TICKS);

        if (this.currentPhaseTick >= FishJumpPath.TOTAL_PHASE_TICKS) {
            this.currentJumpIndex++;
            this.currentPhaseTick = 0;
        }
    }
}
