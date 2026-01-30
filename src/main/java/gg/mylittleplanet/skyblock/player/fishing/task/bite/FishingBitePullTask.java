package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingReelInEvent;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.java.JavaPlugin;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class FishingBitePullTask extends AbstractTask implements Listener {
    private final FishingFloatHookTask floatHookTask;
    private static final double PULL_DOWN_AMOUNT = 0.15;
    private boolean reeledInTime;

    public FishingBitePullTask(@NotNull JavaPlugin plugin,
                               @NotNull FishingFloatHookTask floatHookTask) {
        super(plugin);
        this.floatHookTask = floatHookTask;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .duration(20L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        System.out.println("PLAY PULL TASK");
        INSTANCE.registerListener(this);
        floatHookTask.setFrozen(true);
        floatHookTask.resetHookLocation();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        System.out.println("EXECUTE PULL TASK STEP");
        // Pull the carrier (float) slightly down during bite
        final Location loc = floatHookTask.getCarrier().getLocation().clone();
        loc.setY(loc.getY() - PULL_DOWN_AMOUNT);
        floatHookTask.getCarrier().teleport(loc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        if (reason == CompletionReason.DURATION_REACHED) {
            System.out.println("NOT PULLED IN ON TIME - STARTING NEW CYCLE");
            floatHookTask.startNewCycle();
            return;
        }
        if (reason == CompletionReason.COMPLETED && this.reeledInTime) {
            INSTANCE.unregisterListener(this);
            floatHookTask.resetHookLocation();
            floatHookTask.setFrozen(false);

            System.out.println("PULL TASK COMPLETE - REELED IN ON TIME");
            return;
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onReelIn(PlayerFishingReelInEvent event) {
        System.out.println("REEL IN EVENT");
        if (!event.getFishHookInstance().equals(floatHookTask.getFishHookInstance())) return;

        System.out.println("SET BITE TASK CANCELLED");
        this.reeledInTime = true;
    }
}
