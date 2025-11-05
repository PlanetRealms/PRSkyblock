package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.menu.config.MenuConfig;
import gg.mylittleplanet.skyblock.menu.gui.MenuGUI;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.PlanetNoRemoteServerException;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.PlayerNetworkJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerNetworkQuitEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.remote.listener.RemotePlayerNetworkQuitListener;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.jetbrains.annotations.Nullable;

import java.net.URL;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Handles player login and logout events to manage player data.
 * This listener preloads player data on login and saves it on logout.
 */
@MLPListener
@MLPRemoteListener(RemotePlayerJoinEvent.class)
public class MLPPlayerListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @EventHandler(priority = EventPriority.LOW)
    private void onPlayerJoin(PlayerJoinEvent event) {
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final Player player = event.getPlayer();
            final UUID playerId = player.getUniqueId();
            // this will also preload the player data
            MLPPlayer mlpPlayer = playerManager.get(playerId, true);
            final boolean firstJoin = mlpPlayer == null;

            // if the player is not in the database, create a new MLPPlayer instance
            if (mlpPlayer == null) {
                mlpPlayer = new MLPPlayer(playerId);
                playerManager.add(playerId, mlpPlayer);
            }

            final String playerName = player.getName();
            final String oldPlayerName = mlpPlayer.getPlayerName();

            playerManager.setPlayerName(mlpPlayer, playerName);

            final LocationData previousLocation = mlpPlayer.getLastSeenLocation();
            mlpPlayer.setLastSeenLocation(LocationData.fromBukkitLocation(player.getLocation()));

            final UUID playerPlanetId = playerManager.getPlanetIdForPlayer(playerId);

            CompletableFuture<Boolean> planetLoad = null;
            try {
                planetLoad = planetManager.loadPlanetIfNotLoadedAnywhere(playerPlanetId);
            } catch (PlanetNoRemoteServerException e) {
                player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
                ErrorLog.unexpectedError("Unable to find an available server for loading a planet.", e);
            }

            new MLPPlayerJoinEvent(mlpPlayer, firstJoin).callEvent();
            mlpPlayer.getMomentumData().getMomentumBossBar().addPlayer(player);

            final URL skinUrl = player.getPlayerProfile().getTextures().getSkin();
            this.playerManager.setPlayerTexture(mlpPlayer, skinUrl);
            // check if player joined the network now or if he just switched servers
            if (playerManager.getOnlinePlayers(false).values().stream()
                    .noneMatch(biMap -> biMap.containsKey(playerId))
            ) {
                final MLPPlayer finalMlpPlayer = mlpPlayer;
                // FIXME this has issue. When you try to switch to another server while on some planet (game1 to game2)
                //  it moves you back to game1 to the planet
                if (planetLoad != null) {
                    planetLoad.thenAccept(result -> {
                        if (result) {
                            final PlanetInstance planetInstance = this.planetManager.get(playerPlanetId);
                            // initial load of this planet, so therefore we need to add the player here
                            // network join event fires too early for the planet to be loaded in time
                            planetInstance.getOnlineMembers().add(playerId);
                        }

                        this.teleportToLastLoc(finalMlpPlayer, previousLocation);
                    });
                }

                // FIXME MOVE THIS TO PROXY - is called incorrectly anyways
                new PlayerNetworkJoinEvent(mlpPlayer).callEvent();
            }

            remoteEventBus.post(new RemotePlayerJoinEvent(RemotePlayerData.of(mlpPlayer), playerName, skinUrl, oldPlayerName));
        }));
    }

    private void teleportToLastLoc(MLPPlayer player, @Nullable LocationData lastLoc) {
        final Player bukkitPlayer = player.getOnlinePlayer();
        if (lastLoc == null) {
            bukkitPlayer.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
            return;
        }

        // FIXME if teleported to remote planet, this will break load balancing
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

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

            playerManager.removeFromCache(playerId);
            remoteEventBus.post(new RemotePlayerQuitEvent(playerId, mlpPlayer));

            // if we don't save the player data now but instead with the delayed task
            // it might cause issues if the player is able to join before the task is executed
            playerManager.saveValue(mlpPlayer);

            // check if player left the network. For that we need to have a delayed task and check later if
            // he's still online anywhere
            taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 40, ctx2 -> {
                if (playerManager.getOnlinePlayers(true).values().stream()
                        .noneMatch(biMap -> biMap.containsKey(playerId))) {

                    // we need to save the player data again to update the last seen timestamp
                    mlpPlayer.setLastSeenTimestamp(System.currentTimeMillis());
                    playerManager.saveValue(mlpPlayer);

                    // notify local members
                    RemotePlayerNetworkQuitListener.notifyPlanetMembers(playerId, player.getName(), mlpPlayer.getMemberPlanet());
                    // notify remote members
                    remoteEventBus.post(new RemotePlayerNetworkQuitEvent(playerId, player.getName(), mlpPlayer.getMemberPlanet()));
                }
            }));
        }));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerMove(PlayerMoveEvent event) {
        final MLPPlayer mlpPlayer = playerManager.getFromCache(event.getPlayer().getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.setLastSeenLocation(LocationData.fromBukkitLocation(event.getTo()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerChangedWorld(PlayerTeleportEvent event) {
        final MLPPlayer mlpPlayer = playerManager.getFromCache(event.getPlayer().getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.setLastSeenLocation(LocationData.fromBukkitLocation(event.getPlayer().getLocation()));
    }

    @EventHandler
    public void onPortal(PlayerPortalEvent event) {
        final Player player = event.getPlayer();
        final String worldName = player.getWorld().getName();

        if (WorldManagerConfig.SPAWN_WORLD_NAME.get().equals(worldName)) {
            event.setCancelled(true);

            final UUID playerId = player.getUniqueId();
            final UUID playerPlanetId = this.playerManager.getPlanetIdForPlayer(playerId);
            final String targetServer = this.remotePlanetManager.getServerByPlanetId(playerPlanetId);
            if (targetServer == null) {
                final PlanetData planetData = this.planetDataManager.get(playerId, false);
                if (planetData == null) {
                    // No planet found, we can execute /planet create.
                    final MenuConfig menuConfig = INSTANCE.getMenuConfigManager().getOrThrow(PlanetGlobalConfig.PLANET_CREATION_MENU.get());
                    final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());

                    player.teleport(WorldManagerConfig.SPAWN_LOCATION.get());
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> new MenuGUI(mlpPlayer, menuConfig).show(player)));
                    return;
                }
            }

            player.performCommand("planet go");
            return;
        }

        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(player.getWorld().getName());
        if (planet != null) {
            player.performCommand("nether");
            event.setCancelled(true);
        }
    }
}
