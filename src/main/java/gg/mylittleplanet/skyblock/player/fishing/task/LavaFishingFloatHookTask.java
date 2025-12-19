package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class LavaFishingFloatHookTask extends AbstractTask {

    private final @NotNull FishHook fishHook;
    private final @NotNull ArmorStand carrier;

    // Bobbing animation parameters
    private static final double BOB_AMPLITUDE = 0.016;
    private static final double BOB_SPEED = 0.2;

    private double bobPhase = 0.0;
    private double baseY;

    private TaskContext fishBiteTask;

    public LavaFishingFloatHookTask(@NotNull JavaPlugin plugin,
                                    @NotNull FishHook fishHook,
                                    @NotNull ArmorStand carrier) {
        super(plugin);
        this.fishHook = fishHook;
        this.carrier = carrier;
        this.baseY = carrier.getLocation().getY();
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
        return fishHook.isValid() && carrier.isValid();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        // Keep entities fire-free
        this.fishHook.setFireTicks(0);
        this.carrier.setFireTicks(0);

        // Bobber animation (starts after 10 ticks for stability)
        if (taskContext.getExecutionCount() > 10) {
            if (fishBiteTask == null) {
                // Start fish bite task
                this.fishBiteTask = INSTANCE.getTaskScheduler().schedule(
                        new LavaFishBiteTask(INSTANCE, fishHook)
                );
            }

            baseY = fishHook.getLocation().getY();
            fishHook.setInvisible(true);

            bobPhase += BOB_SPEED;
            final double bobOffset = -Math.sin(bobPhase) * BOB_AMPLITUDE;

            final Location newLocation = carrier.getLocation().clone();
            newLocation.setY(baseY + bobOffset);

            // Eject passengers before teleporting, then re-add
            carrier.teleport(newLocation, TeleportFlag.EntityState.RETAIN_PASSENGERS);
        }
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        if (fishBiteTask != null)
            fishBiteTask.cancel();
    }
}
