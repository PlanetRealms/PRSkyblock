package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.protocol.event.player.UpstreamPlayerPlaySoundEvent;
import gg.mylittleplanet.protocol.event.player.UpstreamPlayerSendMessageEvent;
import gg.mylittleplanet.protocol.event.player.connection.UpstreamPlayerRedirectRequestEvent;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportHandleEvent;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportLocationData;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportPlayerData;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RemotePlayerManager {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    /**
     * Switches the player to a remote server of the specified type.
     * This goes through the proxy which determines the best server to send the player to (load balancing, etc.).
     *
     * @param playerId   The UUID of the player to switch.
     * @param serverType The type of remote server to switch to.
     */
    public void switchToRemoteServer(@NotNull UUID playerId, @NotNull ProtocolServerType serverType) {
        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlayerRedirectRequestEvent(
                playerId,
                serverType,
                true
        ));
    }

    /**
     * Teleport a player (can be remote) to a target remote location and server.
     *
     * @param playerId     Player ID to teleport. Can be local or remote, but must be online.
     * @param targetServer Target server to teleport the player to.
     * @param locationData Location data of where to teleport the player.
     */
    public void teleportToRemoteLocation(@NotNull UUID playerId, @NotNull String targetServer, @NotNull LocationData locationData) {
        final RemoteTeleportLocationData teleportData = new RemoteTeleportLocationData(locationData);
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
        if (mlpPlayer == null) {
            // Player is not here therefore we need to send the data to another server.
            final var event = new RemotePlayerTeleportHandleEvent(playerId, targetServer, teleportData);

            final String playerServer = this.playerManager.getServerByPlayerId(playerId);
            INSTANCE.getRemoteEventBus().postToServer(event, playerServer);
            return;
        }

        mlpPlayer.setRemoteTeleportData(teleportData);
        INSTANCE.getPluginMessagingChannel().sendToServer(mlpPlayer.getOnlinePlayer(), targetServer);
    }

    /**
     * Teleport a player to another player. One of the players needs to be remote, doesn't matter which.
     *
     * @param playerToSendId Player ID of the player to teleport.
     * @param targetPlayerId Player ID of the target player.
     */
    public void teleportToRemotePlayer(@NotNull UUID playerToSendId, @NotNull UUID targetPlayerId) {
        final RemoteTeleportPlayerData teleportData = new RemoteTeleportPlayerData(targetPlayerId);
        final String targetServer = this.playerManager.getServerByPlayerId(targetPlayerId);
        if (targetServer == null) return;

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerToSendId);
        if (mlpPlayer == null) {
            // Player is not here therefore we need to send the data to another server.
            final var event = new RemotePlayerTeleportHandleEvent(playerToSendId, targetServer, teleportData);

            final String playerServer = this.playerManager.getServerByPlayerId(playerToSendId);
            INSTANCE.getRemoteEventBus().postToServer(event, playerServer);
            return;
        }

        mlpPlayer.setRemoteTeleportData(teleportData);
        INSTANCE.getPluginMessagingChannel().sendToServer(mlpPlayer.getOnlinePlayer(), targetServer);
    }


    /**
     * Plays a sound for a remote player.
     *
     * @param playerId The UUID of the player to play the sound for.
     * @param sound    The sound to play.
     * @implNote Only per-player sounds are supported and no location-based sounds.
     */
    public void playSoundOnProxyPlayer(@NotNull UUID playerId, @NotNull MLPSound sound) {
        final var event = new UpstreamPlayerPlaySoundEvent(playerId, sound);
        final var eventBus = INSTANCE.getProxyEventBus();
        eventBus.postToUpstream(event);
    }

    /**
     * Sends a chat message to a remote player. The sound will be played on the proxy server.
     *
     * @param playerId The UUID of the player to send the message to.
     * @param message  The message component to send.
     */
    public void sendMessageToRemotePlayer(@NotNull UUID playerId, @NotNull Component message) {
        final var event = new UpstreamPlayerSendMessageEvent(playerId, message);
        final var eventBus = INSTANCE.getProxyEventBus();
        eventBus.postToUpstream(event);
    }
}
