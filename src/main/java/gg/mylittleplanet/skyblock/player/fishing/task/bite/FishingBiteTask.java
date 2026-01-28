package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

public abstract class FishingBiteTask extends AbstractTask {
    private final @NotNull FishingFloatHookTask floatHookTask;

    public FishingBiteTask(@NotNull FishingFloatHookTask floatHookTask) {
        super(floatHookTask.getPlugin());
        this.floatHookTask = floatHookTask;
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        System.out.println("BITE TASK COMPLETE - reason: " + reason);
        // the player didn't reel the fish in time, otherwise it would've been cancelled
        if (reason != CompletionReason.CANCELLED) {
            floatHookTask.startNewCycle();
            return;
        }

        this.playRodPullAnimation();
    }

    public void playRodPullAnimation() {
        System.out.println("PLAY ROD PULL ANIMATION");
        // FIXME cancel if hook becomes invalid
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(
                new FishingBitePullTask(
                        this.getPlugin(),
                        floatHookTask
                )
        );
    }
}
