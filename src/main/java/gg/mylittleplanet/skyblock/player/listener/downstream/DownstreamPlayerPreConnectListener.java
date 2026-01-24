package gg.mylittleplanet.skyblock.player.listener.downstream;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.event.ProtocolEventSubscriber;
import gg.mylittleplanet.protocol.event.player.connection.DownstreamPlayerPreConnectEvent;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.event.PlayerNetworkJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerForwardEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.player.remote.listener.RemotePlayerJoinListener.notifyPlanetMembers;

@MLPRemoteListener(DownstreamPlayerPreConnectEvent.class)
public class DownstreamPlayerPreConnectListener implements ProtocolEventSubscriber<DownstreamPlayerPreConnectEvent> {
    private final String serverId = INSTANCE.getServerId();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull DownstreamPlayerPreConnectEvent event) {
        final UUID playerId = event.getPlayerId();

        // FIXME what about this?
        this.planetManager.addOnlineMemberToPlanet(playerId);

        // FIXME can't we move this out of this event to something else and make this event go directly to the target server?
        if (event.getPreviousServer() != null) {
            this.playerManager.removeOnlinePlayer(event.getPreviousServer(), playerId);

            final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
            if (mlpPlayer != null) {
                // we hold the player data, it's our job to forward it
                this.playerManager.removeFromCache(playerId);
                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                        new MLPPlayerQuitEvent(mlpPlayer, true).callEvent()
                ));

                INSTANCE.getRemoteEventBus().postToServer(new RemotePlayerForwardEvent(playerId, mlpPlayer), event.getTargetServer());

                this.playerManager.saveValue(mlpPlayer);
            }
        }

        if (event.getTargetServer().equals(this.serverId)) {
            final boolean hasPlayedBefore;
            final boolean initialJoin;

            if (event.getPreviousServer() == null) {
                initialJoin = true;
                // we didn't consider the case when the player is connecting for the first time,
                // so I modified it from the original blueprint.
                // this will also preload the player data
                MLPPlayer mlpPlayer = this.playerManager.get(playerId, true);
                hasPlayedBefore = mlpPlayer == null;

                // if the player is not in the database, create a new MLPPlayer instance
                if (mlpPlayer == null) {
                    mlpPlayer = new MLPPlayer(playerId);
                    this.playerManager.add(playerId, mlpPlayer);
                }

                new PlayerNetworkJoinEvent(mlpPlayer).callEvent();
            } else {
                hasPlayedBefore = false;
                initialJoin = false;
            }

            final CompletableFuture<Player> future = new CompletableFuture<>();
            this.playerManager.getWaitingForPlayer().add(playerId, future);

            future.thenAccept(player -> {
                final MLPPlayer mlpPlayer = this.playerManager.get(playerId, true);
                if (mlpPlayer == null) {
                    // This should never happen, since the data was forwarded before the connection was initiated,
                    // or it was loaded by the method above. If none of those happened,
                    // then it's probably a server crash or a shutdown.
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PROTOCOL_COMMUNICATION,
                            "Unable to find MLPPlayer object! Please report this!"
                    );
                    return;
                }

                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                        new MLPPlayerJoinEvent(mlpPlayer, hasPlayedBefore, initialJoin).callEvent()
                ));

                notifyPlanetMembers(playerId, player.getName(), mlpPlayer.getMemberPlanet());
            });
        }
    }
}
