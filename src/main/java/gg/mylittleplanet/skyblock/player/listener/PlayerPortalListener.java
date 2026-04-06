package gg.mylittleplanet.skyblock.player.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.menu.config.MenuConfig;
import gg.mylittleplanet.skyblock.menu.gui.MenuGUI;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEnterEvent;
import org.bukkit.event.entity.EntityPortalExitEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPortalListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final Cache<UUID, Boolean> portalEnterCache = CacheBuilder.newBuilder()
            .expireAfterWrite(3, TimeUnit.SECONDS)
            .build();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @EventHandler(ignoreCancelled = true)
    public void onPortalEnter(EntityPortalEnterEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (portalEnterCache.getIfPresent(player.getUniqueId()) != null) return;
        final World world = player.getWorld();

        if (!WorldManagerConfig.SPAWN_LOCATION.get().getWorld().equals(world)) return;
        event.setCancelled(true);
        portalEnterCache.put(player.getUniqueId(), true);

        final UUID playerId = player.getUniqueId();
        final UUID playerPlanetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());

        final ProtocolServerType serverType = INSTANCE.getServerType();
        if (serverType == ProtocolServerType.LOBBY) {
            taskScheduler.schedule(Tasks.async(INSTANCE, ctx ->
                    planetManager.runActionLocalOrRemoteSync(
                            "spawn_portal",
                            player,
                            playerPlanetId,
                            planetInstance -> this.executePlanetGo(mlpPlayer, INSTANCE.getServerId(), playerPlanetId),
                            (server, remotePlanetData) -> this.executePlanetGo(mlpPlayer, server, playerPlanetId),
                            () -> {
                                // No planet found, we can execute /planet create.
                                final MenuConfig menuConfig = INSTANCE.getMenuConfigManager().getOrThrow(PlanetGlobalConfig.PLANET_CREATION_MENU.get());

                                player.setVelocity(player.getLocation().getDirection().multiply(-1.25));
                                // can't immediately open a menu cuz of the portal
                                this.taskScheduler.schedule(Tasks.later(INSTANCE, 10L, ctx2 -> new MenuGUI(mlpPlayer, menuConfig).show(player)));
                            },
                            true
                    )));
            return;
        }

        if (serverType == ProtocolServerType.NETHER) {
            this.teleportManager.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
            return;
        }
    }

    @EventHandler(ignoreCancelled = true)
    private void onPortalExit(EntityPortalExitEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        portalEnterCache.invalidate(player.getUniqueId());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent event) {
        final Player player = event.getPlayer();

        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(player.getWorld().getName());
        if (planet == null) return;

        teleportManager.teleportToServerSpawn(player, ProtocolServerType.NETHER);
        event.setCancelled(true);
    }

    private void executePlanetGo(@NotNull MLPPlayer player, @NotNull String server, @NotNull UUID planetId) {
        remotePlanetManager.joinRemotePlanet(player, server, planetId, null);
    }
}
