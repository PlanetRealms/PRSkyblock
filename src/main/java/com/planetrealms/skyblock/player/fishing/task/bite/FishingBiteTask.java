package com.planetrealms.skyblock.player.fishing.task.bite;

import com.planetrealms.skyblock.player.fishing.task.FishingFloatHookTask;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public abstract class FishingBiteTask extends AbstractTask {
    private final @NotNull FishingFloatHookTask floatHookTask;

    public FishingBiteTask(@NotNull FishingFloatHookTask floatHookTask) {
        super(floatHookTask.getPlugin());
        this.floatHookTask = floatHookTask;
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        if (reason == CompletionReason.CANCELLED) return;

        floatHookTask.getFishHookInstance().getTaskScheduler().schedule(
                new FishingBitePullTask(
                        INSTANCE,
                        floatHookTask
                )
        );
    }
}
