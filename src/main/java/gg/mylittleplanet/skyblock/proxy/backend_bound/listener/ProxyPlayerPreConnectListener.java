package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.event.PlayerNetworkJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerForwardEvent;
import gg.mylittleplanet.skyblock.proxy.backend_bound.ProxyBackendBoundEventSubscriber;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyPlayerPreConnectEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.player.remote.listener.RemotePlayerJoinListener.notifyPlanetMembers;

@MLPRemoteListener(ProxyPlayerPreConnectEvent.class)
public class ProxyPlayerPreConnectListener implements ProxyBackendBoundEventSubscriber<ProxyPlayerPreConnectEvent> {
    private final String serverId = INSTANCE.getServerId();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull ProxyPlayerPreConnectEvent event) {
        final UUID playerId = event.getPlayerId();

        if (event.getPreviousServer() != null) {
            this.playerManager.removeOnlinePlayer(event.getPreviousServer(), playerId);

            final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
            if (mlpPlayer != null) {
                // we hold the player data, it's our job to forward it
                this.playerManager.removeFromCache(playerId);
                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                        new MLPPlayerQuitEvent(mlpPlayer, true).callEvent()
                ));

                INSTANCE.getProxyEventBus().postToServer(new RemotePlayerForwardEvent(playerId, mlpPlayer), event.getTargetServer());

                this.playerManager.saveValue(mlpPlayer);
            }
        }

        System.out.println(event.getPreviousServer() + " previous server, " + event.getTargetServer() + " target server");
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
            this.playerManager.getWaitingForPlayer().put(playerId, future);

            final Player possiblePlayer = Bukkit.getPlayer(playerId);
            if (possiblePlayer != null) {
                System.out.println("HOW THE FUCK ARE YOU NOT NULL");
            }

            future.thenAccept(player -> {
                final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
                if (mlpPlayer == null) {
                    // This should never happen, since the data was forwarded before the connection was initiated,
                    // or it was loaded by the method above.
                    System.out.println("Are you getting forwarded");
                    DEBUG_LOGGER.error(
                            DebugSource.PROXY_BACKEND_BOUND,
                            "Unable to find MLPPlayer object! Please report this!"
                    );
                    return;
                }

                System.out.println("Firing MLPPlayerJoinEvent");

                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                        new MLPPlayerJoinEvent(mlpPlayer, hasPlayedBefore, initialJoin).callEvent()
                ));

                notifyPlanetMembers(playerId, player.getName(), mlpPlayer.getMemberPlanet());
            });
        }
    }
}
