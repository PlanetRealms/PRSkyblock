package gg.mylittleplanet.skyblock.planet.task;

import gg.mylittleplanet.toolkit.task.Task;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

/**
 * A wrapper task that associates a task with a unique ID.
 * When the task completes, it removes itself from the PlanetTaskScheduler's tracking map.
 */
@RequiredArgsConstructor
public class PlanetIdTask implements Task {
    private final PlanetTaskScheduler planetScheduler;
    private final String taskId;
    private final Task task;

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
        return task.getConfiguration();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        task.onStart(context);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        task.onComplete(context, reason);
        planetScheduler.removeIdTask(taskId);
    }
}
