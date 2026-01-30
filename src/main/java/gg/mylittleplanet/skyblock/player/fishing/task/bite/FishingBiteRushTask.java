package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

/**
 * After a successful bite (player reeled in during FishingBitePullTask),
 * this task makes the hook/float “run away” from the player for a while.
 * <p>
 * Later you can add a minigame that lets the player slowly reel it back in.
 */
@Getter
public class FishingBiteRushTask extends AbstractTask {

    private final @NotNull JavaPlugin plugin;
    private final @NotNull FishingFloatHookTask floatHookTask;
    private final @NotNull FishHookInstance fishHookInstance;

    // How fast the hook runs away
    private static final double RUSH_SPEED_PER_TICK = 0.08;

    public FishingBiteRushTask(@NotNull JavaPlugin plugin,
                               @NotNull FishingFloatHookTask floatHookTask) {
        super(plugin);
        this.plugin = plugin;
        this.floatHookTask = floatHookTask;
        this.fishHookInstance = floatHookTask.getFishHookInstance();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(fishHookInstance::isValid)
                .duration(60L)
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        System.out.println("START BITE RUSH TASK");
        // Make sure the float is not frozen anymore so it can move
        floatHookTask.setFrozen(false);
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        final MLPPlayer mlpPlayer = fishHookInstance.getOwner();
        final Player player = mlpPlayer.getOnlinePlayer();
        // FIXME you sure? what happens if I leave? Actually interested if the reel in event is called
        if (player == null) {
            context.cancel();
            return;
        }

        // Current carrier (bobber) location
        final Location carrierLoc = floatHookTask.getCarrier().getLocation().clone();

        // Direction from player to carrier (so we can go further away from the player)
        final Location playerEye = player.getEyeLocation();
        Vector dir = carrierLoc.toVector().subtract(playerEye.toVector());

        if (dir.lengthSquared() == 0)
            // If somehow exactly same position, just push in direction of player's look
            dir = playerEye.getDirection().multiply(-1);

        dir.normalize().multiply(RUSH_SPEED_PER_TICK);

        // Apply movement
        carrierLoc.add(dir);

        // Keep same Y as current carrier position (or you can allow some slight up/down variance)
        carrierLoc.setY(floatHookTask.getCarrier().getLocation().getY());
        floatHookTask.getCarrier().teleport(carrierLoc, TeleportFlag.EntityState.RETAIN_PASSENGERS);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        System.out.println("END BITE RUSH TASK: " + reason);
        // For now, we just stop the rush; later you can start the minigame task here.
        // Example placeholder:
        // fishHookInstance.getTaskScheduler().schedule(new FishingReelMinigameTask(plugin, floatHookTask, ...));
    }
}
