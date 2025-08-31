package gg.mylittleplanet.skyblock.task;

import gg.mylittleplanet.toolkit.task.Task;
import gg.mylittleplanet.toolkit.task.TaskContext;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

@RequiredArgsConstructor
public class TickBalancedScheduler extends TaskScheduler {
    private final @NotNull TickLoadDistributor tickLoadDistributor;
    private final int minTick;
    private final int maxTick;

    public @NotNull TaskContext schedule(@NotNull Task task, @Range(from = 1, to = 10) int intensity) {
        final int initialTick = tickLoadDistributor.getBestTick(minTick, maxTick, intensity);
        final TickBalancedTask balancedTask = new TickBalancedTask(tickLoadDistributor, task, intensity, initialTick);
        tickLoadDistributor.registerTask(initialTick, intensity);

        return this.schedule(balancedTask);
    }
}
