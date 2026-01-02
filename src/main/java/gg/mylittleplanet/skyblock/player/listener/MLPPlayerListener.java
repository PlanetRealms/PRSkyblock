package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.exception.PlanetNoRemoteServerException;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.PlayerNetworkJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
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
    private final RemoteServerType serverType = INSTANCE.getServerType();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        final CompletableFuture<Player> future = this.playerManager.getWaitingForPlayer().remove(player.getUniqueId());
        if (future != null)
            future.complete(player);
    }

    @EventHandler(priority = EventPriority.LOWEST)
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

        final RemoteTeleportData<?> teleportData = mlpPlayer.getRemoteTeleportData();
        if (planetLoad != null) {
            planetLoad.thenAccept(result -> {
                if (result) {
                    final PlanetInstance planetInstance = this.planetManager.get(playerPlanetId);
                    if (planetInstance != null)
                        // initial load of this planet, so we need to add the player here
                        // planet can also not be here if this is a lobby
                        planetInstance.getOnlineMembers().add(playerId);
                }

                // player is supposed to go to somewhere specific here
                if (teleportData != null) {
                    teleportData.handleTeleport(mlpPlayer);
                    mlpPlayer.setRemoteTeleportData(null);
                // it's an initial join to a planet server, meaning we should move him to his last location
                } else if (event.isInitialJoin() && INSTANCE.getServerType() == RemoteServerType.PLANETS) {
                    final LocationData lastLoc = mlpPlayer.getLastSeenLocations().get(serverType);
                    if (lastLoc != null) {
                        final var planetInstance = this.planetManager.getInstanceFromWorld(lastLoc.worldName());
                        if (planetInstance != null) {
                            planetInstance.joinPlayer(player, lastLoc.toBukkitLocation());
                        } else {
                            // FIXME Think
                        }
                    } else {
                        teleportManager.teleportToServerSpawn(player, serverType);
                    }
                } else {
                    // FIXME DO WHAT?
                }
            });
        } else {
            teleportManager.teleportToServerSpawn(player, serverType);
        }

        mlpPlayer.setLastServerType(serverType);
        mlpPlayer.getMomentumData().getMomentumBossBar().addPlayer(player);
    }

    @EventHandler
    public void onNetworkJoin(PlayerNetworkJoinEvent event) {
        final MLPPlayer player = event.getPlayer();

        this.planetManager.addOnlineMemberToPlanet(player.getPlayerId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerMove(PlayerMoveEvent event) {
        final MLPPlayer mlpPlayer = playerManager.getFromCache(event.getPlayer().getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.getLastSeenLocations().put(serverType, LocationData.fromBukkitLocation(event.getTo()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerChangedWorld(PlayerTeleportEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.getLastSeenLocations().put(serverType, LocationData.fromBukkitLocation(player.getLocation()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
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
                                DebugSource.PLAYER_DATA,
                                "Failed to delete player data files for player " + playerId,
                                e
                        );
                    }
                }
        ));
    }
}
