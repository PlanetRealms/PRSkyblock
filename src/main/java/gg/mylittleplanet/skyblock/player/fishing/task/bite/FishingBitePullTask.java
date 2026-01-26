package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import lombok.Getter;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class FishingBitePullTask extends AbstractTask {
    private final FishingFloatHookTask floatHookTask;
    private static final double PULL_DOWN_AMOUNT = 0.1;  // Slight downward pull on carrier

    public FishingBitePullTask(@NotNull JavaPlugin plugin,
                               @NotNull FishingFloatHookTask floatHookTask) {
        super(plugin);
        this.floatHookTask = floatHookTask;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .duration(20L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        // Pull the carrier (float) slightly down during bite
        final Location loc = floatHookTask.getCarrier().getLocation().clone();
        loc.setY(loc.getY() - PULL_DOWN_AMOUNT);
        floatHookTask.getCarrier().teleport(loc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        // FIXME if pulled within this time, start the reel-in sequence, otherwise start a new cycle for the float
        System.out.println("PULL TASK COMPLETE - reason: " + reason);
    }
}
