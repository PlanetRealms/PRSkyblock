package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.protocol.event.player.UpstreamPlayerPlaySoundEvent;
import gg.mylittleplanet.protocol.event.player.connection.UpstreamPlayerRedirectRequestEvent;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportEvent;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportToPlayerEvent;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportPlayerData;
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
    public void switchToRemoteServer(@NotNull UUID playerId, @NotNull ProtocolServerType serverType) {
        INSTANCE.getProxyEventBus().post(new UpstreamPlayerRedirectRequestEvent(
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


    // FIXME finish and document. AND REPLACE ALL EVENTS WITH THIS AND PROTOCOL MSG EVENT! SOME EVENTS WILL BE REMOVED COMPLETELY (the ones which just notify members)!
    public void playSoundOnProxyPlayer(@NotNull UUID playerId, @NotNull MLPSound sound) {
        final var event = new UpstreamPlayerPlaySoundEvent(playerId, sound);
        final var eventBus = INSTANCE.getProxyEventBus();
        eventBus.postToUpstream(event);
    }
}
