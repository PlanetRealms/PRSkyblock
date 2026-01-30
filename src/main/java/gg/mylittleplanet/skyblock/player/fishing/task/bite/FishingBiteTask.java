package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public abstract class FishingBiteTask extends AbstractTask {
    private final @NotNull FishingFloatHookTask floatHookTask;

    public FishingBiteTask(@NotNull FishingFloatHookTask floatHookTask) {
        super(floatHookTask.getPlugin());
        this.floatHookTask = floatHookTask;
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        System.out.println("BITE TASK COMPLETE: " + reason);
//        if (reason != CompletionReason.CANCELLED) {
//            floatHookTask.startNewCycle();
//            return;
//        }

        // FIXME play only if hook is still valid
        this.playRodPullAnimation();
    }

    public void playRodPullAnimation() {
        // FIXME cancel if hook becomes invalid
        System.out.println("SCHEDULING PULL TASK");
        floatHookTask.getFishHookInstance().getTaskScheduler().schedule(
                new FishingBitePullTask(
                        INSTANCE,
                        floatHookTask
                )
        );
    }
}
