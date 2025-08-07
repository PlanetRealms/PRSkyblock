package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlayerQuitEvent.class)
public class RemotePlayerQuitListener implements EventSubscriber<RemotePlayerQuitEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerQuitEvent event) {
        final UUID playerId = event.getPlayerId();

        playerManager.removeOnlinePlayer(event.getInstanceId(), playerId);
        if (Bukkit.getPlayer(playerId) != null)
            playerManager.add(playerId, event.getRemoteData()); // override data
    }
}
