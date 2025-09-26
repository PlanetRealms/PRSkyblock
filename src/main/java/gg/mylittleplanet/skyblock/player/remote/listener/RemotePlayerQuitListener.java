package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerQuitEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerQuitEvent.class)
public class RemotePlayerQuitListener implements EventSubscriber<RemotePlayerQuitEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public void onEvent(@NotNull RemotePlayerQuitEvent event) {
        final UUID playerId = event.getPlayerId();

        playerManager.removeOnlinePlayer(event.getInstanceId(), playerId);
        // this is done to forward the data over to the next server the player will be joining
        playerManager.add(playerId, event.getRemoteData()); // override data

        this.taskScheduler.schedule(Tasks.later(INSTANCE, 40, ctx -> {
            if (Bukkit.getPlayer(playerId) == null)
                playerManager.removeFromCache(playerId);
        }));
    }
}
