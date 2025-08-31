package gg.mylittleplanet.skyblock.task;

import gg.mylittleplanet.toolkit.task.Task;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

/**
 * A wrapper task that associates a task with a unique ID.
 * When the task completes, it removes itself from the PlanetTaskScheduler's tracking map.
 */
@RequiredArgsConstructor
class TickBalancedTask implements Task {
    private final TickLoadDistributor tickLoadDistributor;
    private final Task task;
    private final @Range(from = 1, to = 10) int intensity;
    private final int initialDelay;

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        task.execute(taskContext);
    }

    @Override
    public @NotNull JavaPlugin getPlugin() {
        return task.getPlugin();
    }

    @Override
    public @NotNull TaskConfiguration getConfiguration() {
        return task.getConfiguration().toBuilder()
                .initialDelay(initialDelay)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        task.onStart(context);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        task.onComplete(context, reason);
        tickLoadDistributor.unregisterTask(initialDelay, intensity);
    }
}
