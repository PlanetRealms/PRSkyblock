package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportEvent;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportToPlayerEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@RequiredArgsConstructor
public class RemotePlayerManager {

    public void teleportToRemoteLocation(@NotNull String targetServer, @NotNull Player player, @NotNull LocationData locationData) {
        final var event = new RemotePlayerTeleportEvent(player.getUniqueId(), locationData);
        if (targetServer.equals(INSTANCE.getServerId())) {
            final var localEventBus = INSTANCE.getLocalEventBus();
            localEventBus.post(event);
        } else {
            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
            remoteEventBus.postToServer(event, targetServer);
        }
        INSTANCE.getPluginMessagingChannel().sendToServer(player, targetServer);
    }

    public void teleportToRemotePlayer(@NotNull String targetServer, @NotNull UUID playerToSendId, @NotNull UUID playerToSendToId) {
        final String playerToSendName = INSTANCE.getPlayerManager().getPlayerNameById(playerToSendId);
        if (playerToSendName == null) {
            ErrorLog.unexpectedError(
                    DebugSource.PLAYER_TP,
                    "Failed to send player to remote player, player name not found for id: " + playerToSendId
            );
            return;
        }

        final var event = new RemotePlayerTeleportToPlayerEvent(playerToSendId, playerToSendToId);

        if (targetServer.equals(INSTANCE.getServerId())) {
            final var localEventBus = INSTANCE.getLocalEventBus();
            localEventBus.post(event);
        } else {
            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
            remoteEventBus.postToServer(new RemotePlayerTeleportToPlayerEvent(playerToSendId, playerToSendToId), targetServer);
        }
        INSTANCE.getPluginMessagingChannel().sendToServer(Bukkit.getOnlinePlayers().stream().findFirst().orElseThrow(), playerToSendName, targetServer);
    }
}
