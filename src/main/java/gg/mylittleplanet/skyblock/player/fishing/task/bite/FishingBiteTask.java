package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingReelInEvent;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

public abstract class FishingBiteTask extends AbstractTask implements Listener {
    private final @NotNull FishingFloatHookTask floatHookTask;
    private boolean cancelled;

    public FishingBiteTask(@NotNull FishingFloatHookTask floatHookTask) {
        super(floatHookTask.getPlugin());
        this.floatHookTask = floatHookTask;
        MLPSkyblock.INSTANCE.registerListener(this);
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (cancelled)
            taskContext.cancel();
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        MLPSkyblock.INSTANCE.unregisterListener(this);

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

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onReelIn(PlayerFishingReelInEvent event) {
        System.out.println("REEL IN EVENT");
        if (!event.getFishHookInstance().equals(floatHookTask.getFishHookInstance())) return;

        System.out.println("SET BITE TASK CANCELLED");
        this.cancelled = true;
    }
}
