package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlayerDataModifyEvent.class)
public class RemotePlayerDataModifyListener implements EventSubscriber<RemotePlayerDataModifyEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerDataModifyEvent event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlayerData data = event.getData();
        if (Bukkit.getPlayer(playerId) == null)
            playerManager.addOnlinePlayer(event.getInstanceId(), data);
        else {
            final MLPPlayer player = playerManager.get(playerId);
            if (player == null) return;

            data.modify(player);
        }
    }
}
