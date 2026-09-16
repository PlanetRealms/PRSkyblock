package com.planetrealms.skyblock.player.fishing.task.bite;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.fishing.FishHookInstance;
import com.planetrealms.skyblock.player.fishing.event.PlayerFishingReelInEvent;
import com.planetrealms.skyblock.player.fishing.task.FishingFloatHookTask;
import com.planetrealms.skyblock.player.fishing.task.bite.minigame.FishingReelMinigameTask;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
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

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_FISHING,
                String.format("FishingBitePullTask started for player %s", fishHookInstance.getOwner().getPlayerNameSafe())
        );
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
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_FISHING,
                String.format("FishingBitePullTask executing for player %s", fishHookInstance.getOwner().getPlayerNameSafe())
        );
        // Pull the carrier (float) slightly down during bite
        final Location loc = floatHookTask.getCarrier().getLocation().clone();
        loc.setY(loc.getY() - PULL_DOWN_AMOUNT);
        floatHookTask.getCarrier().teleport(loc);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_FISHING,
                String.format(
                        "FishingBitePullTask completed for player %s with reason: %s , reeledInTime: %s",
                        fishHookInstance.getOwner().getPlayerNameSafe(),
                        reason,
                        this.reeledInTime
                )
        );
        HandlerList.unregisterAll(this);

        final var player = floatHookTask.getFishHookInstance().getOwner().getOnlinePlayer();
        if (player != null && player.isOnline())
            player.sendActionBar(Component.empty());

        if (this.reeledInTime) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_FISHING,
                    String.format("Player %s reeled in on time, starting minigame.", fishHookInstance.getOwner().getPlayerNameSafe())
            );
            fishHookInstance.getTaskScheduler().schedule(
                    new FishingReelMinigameTask(
                            INSTANCE,
                            floatHookTask
                    )
            );
            return;
        }
        if (reason == CompletionReason.DURATION_REACHED) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_FISHING,
                    String.format("FishingBitePullTask duration reached for player %s, starting new cycle.", fishHookInstance.getOwner().getPlayerNameSafe())
            );
            floatHookTask.startNewCycle();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onReelIn(PlayerFishingReelInEvent event) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_FISHING,
                String.format("PlayerFishingReelInEvent received for player %s", fishHookInstance.getOwner().getPlayerNameSafe())
        );
        if (!event.getFishHookInstance().equals(fishHookInstance)) return;
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_FISHING,
                String.format("PlayerFishingReelInEvent matches current fish hook instance for player %s", fishHookInstance.getOwner().getPlayerNameSafe())
        );

        this.reeledInTime = true;
        event.setCancelled(true);
    }
}
