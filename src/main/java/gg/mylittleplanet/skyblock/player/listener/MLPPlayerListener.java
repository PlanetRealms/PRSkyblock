package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.event.player.UpstreamPlayerBroadcastEvent;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.exception.PlanetNoRemoteServerException;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.event.PlayerNetworkJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.net.URL;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Handles player login and logout events to manage player data.
 * This listener preloads player data on login and saves it on logout.
 */
@MLPListener
public class MLPPlayerListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final ProtocolServerType serverType = INSTANCE.getServerType();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @EventHandler(ignoreCancelled = true)
    public void onJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();

        event.joinMessage(null);

        final CompletableFuture<Player> future = this.playerManager.getWaitingForPlayer().remove(player.getUniqueId());
        if (future != null)
            future.complete(player);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    private void onPlayerJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final UUID playerId = mlpPlayer.getPlayerId();

        final String playerName = player.getName();
        final String oldPlayerName = mlpPlayer.getPlayerName();

        this.playerManager.setPlayerName(mlpPlayer, playerName);

        final URL skinUrl = player.getPlayerProfile().getTextures().getSkin();
        this.playerManager.setPlayerTexture(mlpPlayer, skinUrl);

        INSTANCE.getRemoteEventBus().post(new RemotePlayerJoinEvent(RemotePlayerData.of(mlpPlayer), playerName, skinUrl, oldPlayerName, event.isInitialJoin()));

        final UUID playerPlanetId = this.playerManager.getPlanetIdForPlayer(playerId);

        CompletableFuture<Boolean> planetLoad = null;
        try {
            planetLoad = planetManager.loadPlanetIfNotLoadedAnywhere(playerId, playerPlanetId);
        } catch (PlanetNoRemoteServerException ignored) {
            // Ignore the exception. Planet server might not be available.
        }

        if (planetLoad != null) {
            planetLoad.thenAccept(result -> {
                if (result) {
                    final PlanetInstance planetInstance = this.planetManager.get(playerPlanetId);
                    if (planetInstance != null)
                        // initial load of this planet, so we need to add the player here
                        // planet can also not be here if this is a lobby
                        planetInstance.addOnlineMember(playerId);
                }

                teleportManager.handleJoinLocation(mlpPlayer, event.isInitialJoin());
            });
        } else {
            // planet load fails. There is no planet server available for this player
            teleportManager.teleportToServerSpawn(player, serverType);
        }

        mlpPlayer.setLastServerType(serverType);
        mlpPlayer.getMomentumData().getMomentumBossBar().addPlayer(player);

        if (event.isInitialJoin())
            PlayerConfig.getConnectionConfigData(player)
                    .ifPresent(data -> {
                        final String message = data.joinMessage();
                        this.broadcastConnectionMessage(player, message);
                    });
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onQuit(MLPPlayerQuitEvent event) {
        if (event.isSwitchingServers()) return;

        final Player player = event.getPlayer().getOnlinePlayer();

        // FIXME the player can already be null here, so that's an issue. We do need to send the quit message though
        PlayerConfig.getConnectionConfigData(player)
                .ifPresent(data -> {
                    final String message = data.quitMessage();
                    this.broadcastConnectionMessage(player, message);
                });
    }

    @EventHandler(ignoreCancelled = true)
    public void onNetworkJoin(PlayerNetworkJoinEvent event) {
        final MLPPlayer player = event.getPlayer();

        this.planetManager.addOnlineMemberToPlanet(player.getPlayerId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerMove(PlayerMoveEvent event) {
        final MLPPlayer mlpPlayer = playerManager.getFromCache(event.getPlayer().getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.getLastSeenLocations().put(serverType, LocationDataParser.fromBukkitLocation(event.getTo()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerChangedWorld(PlayerTeleportEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.getLastSeenLocations().put(serverType, LocationDataParser.fromBukkitLocation(player.getLocation()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();

        event.quitMessage(null);

        final UUID playerId = player.getUniqueId();
        // the first world is always the main world where player data is stored
        final World dataWorld = Bukkit.getWorlds().getFirst();
        final File playerDataFile = new File(dataWorld.getWorldFolder(), "playerdata/" + playerId + ".dat");
        final File playerDataFileOld = new File(dataWorld.getWorldFolder(), "playerdata/" + playerId + ".dat_old");
        taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 20L, ctx -> {
                    try {
                        if (playerDataFile.exists())
                            playerDataFile.delete();
                        if (playerDataFileOld.exists())
                            playerDataFileOld.delete();
                    } catch (Exception e) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_DATA,
                                "Failed to delete player data files for player " + playerId,
                                e
                        );
                    }
                }
        ));
    }

    private void broadcastConnectionMessage(@NotNull Player player, @NotNull String message) {
        if (message.isEmpty()) return;

        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlayerBroadcastEvent(
                message.replace(
                        "<player>", player.getName()
                )
        ));
    }
}
