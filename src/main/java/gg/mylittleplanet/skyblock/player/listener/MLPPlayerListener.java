package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.menu.config.MenuConfig;
import gg.mylittleplanet.skyblock.menu.gui.MenuGUI;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

import java.io.File;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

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

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        final CompletableFuture<Player> future = this.playerManager.getWaitingForPlayer().remove(player.getUniqueId());
        if (future != null)
            future.complete(player);
    }

    @EventHandler(priority = EventPriority.LOW)
    private void onPlayerJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final RemoteServerType serverType = MLPConfig.SERVER_TYPE.get();

        mlpPlayer.getLastSeenLocations().put(serverType, LocationData.fromBukkitLocation(player.getLocation()));
        mlpPlayer.setLastServerType(serverType);
        mlpPlayer.getMomentumData().getMomentumBossBar().addPlayer(player);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerMove(PlayerMoveEvent event) {
        final MLPPlayer mlpPlayer = playerManager.getFromCache(event.getPlayer().getUniqueId());
        if (mlpPlayer == null) return;

        final RemoteServerType serverType = MLPConfig.SERVER_TYPE.get();
        mlpPlayer.getLastSeenLocations().put(serverType, LocationData.fromBukkitLocation(event.getTo()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerChangedWorld(PlayerTeleportEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        final RemoteServerType serverType = MLPConfig.SERVER_TYPE.get();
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
                        INSTANCE.getLogger().log(Level.SEVERE, "Failed to delete player data files for player " + playerId, e);
                    }
                }
        ));
    }

    // FIXME separate listener!!! gosh
    @EventHandler
    public void onPortal(PlayerPortalEvent event) {
        final Player player = event.getPlayer();
        final String worldName = player.getWorld().getName();

        if (WorldManagerConfig.SPAWN_WORLD_NAME.get().equals(worldName)) {
            event.setCancelled(true);

            final UUID playerId = player.getUniqueId();
            final UUID playerPlanetId = this.playerManager.getPlanetIdForPlayer(playerId);

            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                planetManager.runActionLocalOrRemoteSync(
                        "spawn_portal",
                        player,
                        playerPlanetId,
                        planetInstance -> player.performCommand("planet go"),
                        (server, remotePlanetData) -> player.performCommand("planet go"),
                        () -> {
                            // No planet found, we can execute /planet create.
                            final MenuConfig menuConfig = INSTANCE.getMenuConfigManager().getOrThrow(PlanetGlobalConfig.PLANET_CREATION_MENU.get());
                            final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());

                            player.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> new MenuGUI(mlpPlayer, menuConfig).show(player)));
                        }
                );
            }));
            return;
        }

        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(player.getWorld().getName());
        if (planet != null) {
            player.performCommand("nether");
            event.setCancelled(true);
        }
    }
}
