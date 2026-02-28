package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingReelInEvent;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame.FishingReelMinigameTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import io.papermc.paper.entity.TeleportFlag;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class FishingBitePullTask extends AbstractTask implements Listener {
    private final FishingFloatHookTask floatHookTask;
    private final FishHookInstance fishHookInstance;
    private static final double PULL_DOWN_AMOUNT = 0.2;
    private boolean reeledInTime;

    public FishingBitePullTask(@NotNull JavaPlugin plugin,
                               @NotNull FishingFloatHookTask floatHookTask) {
        super(plugin);
        this.floatHookTask = floatHookTask;
        this.fishHookInstance = floatHookTask.getFishHookInstance();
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
        Bukkit.getPluginManager().registerEvents(this, INSTANCE);
        floatHookTask.setFrozen(true);
        floatHookTask.resetHookLocation();

        final Player player = floatHookTask.getFishHookInstance().getOwner().getOnlinePlayer();
        if (player != null && player.isOnline()) {
            player.playSound(
                    player.getLocation(),
                    Sound.ENTITY_FISHING_BOBBER_SPLASH,
                    1.0f,
                    1.0f
            );

            player.sendActionBar(Component.text("CLICK TO REEL IN!", NamedTextColor.GREEN).decorate(TextDecoration.BOLD));
        }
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
        HandlerList.unregisterAll(this);

        final var player = floatHookTask.getFishHookInstance().getOwner().getOnlinePlayer();
        if (player != null && player.isOnline()) 
            player.sendActionBar(Component.empty());
        
        if (this.reeledInTime) {
            fishHookInstance.getTaskScheduler().schedule(
                    new FishingReelMinigameTask(
                            INSTANCE,
                            floatHookTask
                    )
            );
            return;
        }
        if (reason == CompletionReason.DURATION_REACHED)
            floatHookTask.startNewCycle();
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onReelIn(PlayerFishingReelInEvent event) {
        if (!event.getFishHookInstance().equals(fishHookInstance)) return;

        this.reeledInTime = true;
        event.setCancelled(true);
    }
}
