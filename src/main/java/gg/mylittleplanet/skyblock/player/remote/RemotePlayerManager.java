package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportEvent;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportToPlayerEvent;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportPlayerData;
import gg.mylittleplanet.skyblock.proxy.proxy_bound.event.player.ProxyPlayerRedirectEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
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

    /**
     * Switches the player to a remote server of the specified type.
     * This goes through the proxy which determines the best server to send the player to (load balancing, etc.).
     *
     * @param playerId   The UUID of the player to switch.
     * @param serverType The type of remote server to switch to.
     */
    public void switchToRemoteServer(@NotNull UUID playerId, @NotNull RemoteServerType serverType) {
        INSTANCE.getProxyEventBus().post(new ProxyPlayerRedirectEvent(
                playerId,
                serverType,
                true
        ));
    }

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

    public void teleportToRemotePlayer(@NotNull String targetServer, @NotNull MLPPlayer playerToSend, @NotNull UUID playerToSendToId) {
        final UUID playerToSendId = playerToSend.getPlayerId();
        final String playerToSendName = playerToSend.getPlayerName();

        playerToSend.setRemoteTeleportData(new RemoteTeleportPlayerData(
                playerToSendToId
        ));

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
