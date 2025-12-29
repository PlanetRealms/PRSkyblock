package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.exception.PlanetNoRemoteServerException;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerForwardEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.proxy.backend_bound.ProxyBackendBoundEventSubscriber;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyPlayerSwitchServerEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.net.URL;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME RemotePlayerForwardListener, ProxyPlayerNetworkPostJoinListener and ProxyPlayerSwitchServerListener needs to be merged and simplified
@MLPRemoteListener(ProxyPlayerSwitchServerEvent.class)
public class ProxyPlayerSwitchServerListener implements ProxyBackendBoundEventSubscriber<ProxyPlayerSwitchServerEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull ProxyPlayerSwitchServerEvent event) {
        final UUID playerId = event.getPlayerId();

        if (event.isRedirected() && event.getTargetServer().equals(INSTANCE.getServerId())) {
            // we're here due to a server shutdown, and this player got redirected to us
            // so we have to load their player data
            // we don't have to remove the remote player since the remote shutdown event already took care of that
            final MLPPlayer mlpPlayer = this.playerManager.get(playerId, true);
            // it should be guaranteed to be a valid player since they got here from a previous server
            final UUID playerPlanetId = this.playerManager.getPlanetIdForPlayer(playerId);
            final RemoteServerType serverType = MLPConfig.SERVER_TYPE.get();
            final LocationData previousLocation = mlpPlayer.getLastSeenLocations().get(serverType);

            CompletableFuture<Boolean> planetLoad = null;
            try {
                planetLoad = planetManager.loadPlanetIfNotLoadedAnywhere(playerId, playerPlanetId);
            } catch (PlanetNoRemoteServerException ignored) {
                // Ignore the exception. Planet server might not be available.
            }

            final CompletableFuture<Player> future = new CompletableFuture<>();
            this.playerManager.getWaitingForPlayer().put(playerId, future);

            final CompletableFuture<Boolean> finalPlanetLoad = planetLoad;
            future.thenAccept(player -> {
                System.out.println("Redirected join (proxy)!");
                new MLPPlayerJoinEvent(mlpPlayer, false).callEvent(); // this is guaranteed to be false since it was a forwarded one

                final URL skinUrl = player.getPlayerProfile().getTextures().getSkin();

                INSTANCE.getRemoteEventBus().post(new RemotePlayerJoinEvent(
                        RemotePlayerData.of(mlpPlayer),
                        mlpPlayer.getPlayerName(),
                        skinUrl,
                        mlpPlayer.getPlayerName(),
                        false
                ));

                if (finalPlanetLoad != null) {
                    finalPlanetLoad.thenAccept(result -> {
                        if (result) {
                            final PlanetInstance planetInstance = this.planetManager.get(playerPlanetId);
                            // initial load of this planet, so we need to add the player here
                            planetInstance.getOnlineMembers().add(playerId);
                        }

                        if (serverType.isTeleportToSpawn()) {
                            System.out.println("Teleporting to spawn!");
                            player.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
                        }
                    });
                }
            });
            return;
        }

        this.playerManager.removeOnlinePlayer(event.getPreviousServer(), playerId);

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);
        if (mlpPlayer == null) return;

        this.playerManager.removeFromCache(playerId);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                new MLPPlayerQuitEvent(mlpPlayer, true).callEvent()
        ));

        INSTANCE.getProxyEventBus().postToServer(new RemotePlayerForwardEvent(playerId, mlpPlayer), event.getTargetServer());

        this.playerManager.saveValue(mlpPlayer);
    }
}
