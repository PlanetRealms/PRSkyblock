package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.PlanetNoRemoteServerException;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.PlayerNetworkJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyPlayerNetworkPostJoinEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.URL;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.player.remote.listener.RemotePlayerJoinListener.notifyPlanetMembers;

@MLPRemoteListener(ProxyPlayerNetworkPostJoinEvent.class)
public class ProxyPlayerNetworkPostJoinListener implements EventSubscriber<ProxyPlayerNetworkPostJoinEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull ProxyPlayerNetworkPostJoinEvent event) {
        // This is already run async.
        if (!event.getTargetServer().equals(INSTANCE.getServerId())) return;

        final UUID playerId = event.getPlayerId();

        // this will also preload the player data
        MLPPlayer mlpPlayer = this.playerManager.get(playerId, true);
        final boolean firstJoin = mlpPlayer == null;

        // if the player is not in the database, create a new MLPPlayer instance
        if (mlpPlayer == null) {
            mlpPlayer = new MLPPlayer(playerId);
            this.playerManager.add(playerId, mlpPlayer);
        }

        final String playerName = event.getPlayerName();
        final String oldPlayerName = mlpPlayer.getPlayerName();

        this.playerManager.setPlayerName(mlpPlayer, playerName);

        final Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            INSTANCE.getLogger().severe("Unable to find player object! Please report this!");
            return;
        }

        final LocationData previousLocation = mlpPlayer.getLastSeenLocation();

        final UUID playerPlanetId = this.playerManager.getPlanetIdForPlayer(playerId);

        CompletableFuture<Boolean> planetLoad = null;
        try {
            planetLoad = planetManager.loadPlanetIfNotLoadedAnywhere(playerPlanetId);
        } catch (PlanetNoRemoteServerException e) {
            player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
            ErrorLog.unexpectedError("Unable to find an available server for loading a planet.", e);
        }

        final MLPPlayer finalMlpPlayer1 = mlpPlayer;
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                new MLPPlayerJoinEvent(finalMlpPlayer1, firstJoin).callEvent()
        ));

        final URL skinUrl = player.getPlayerProfile().getTextures().getSkin();
        this.playerManager.setPlayerTexture(mlpPlayer, skinUrl);
        if (planetLoad != null) {
            final MLPPlayer finalMlpPlayer = mlpPlayer;
            planetLoad.thenAccept(result -> {
                if (result) {
                    final PlanetInstance planetInstance = this.planetManager.get(playerPlanetId);
                    // initial load of this planet, so we need to add the player here
                    planetInstance.getOnlineMembers().add(playerId);
                }

                this.teleportToLastLoc(finalMlpPlayer, previousLocation);
            });
        }

        new PlayerNetworkJoinEvent(mlpPlayer).callEvent();

        this.remoteEventBus.post(new RemotePlayerJoinEvent(RemotePlayerData.of(mlpPlayer), playerName, skinUrl, oldPlayerName, true));
        notifyPlanetMembers(playerId, playerName, mlpPlayer.getMemberPlanet());
    }

    private void teleportToLastLoc(MLPPlayer player, @Nullable LocationData lastLoc) {
        final Player bukkitPlayer = player.getOnlinePlayer();
        if (lastLoc == null) {
            bukkitPlayer.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
            return;
        }

        teleportManager.teleportSafely(bukkitPlayer, lastLoc, false)
                .thenAccept(result -> {
                    if (!result)
                        bukkitPlayer.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
                })
                .exceptionally(ex -> {
                    ErrorLog.unexpectedError(bukkitPlayer, "Failed to teleport to last known location " + lastLoc, ex);
                    return null;
                });
    }
}
