package com.planetrealms.skyblock.player.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.skyblock.world.WorldManagerConfig;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEnterEvent;
import org.bukkit.event.entity.EntityPortalExitEvent;
import org.bukkit.event.player.PlayerPortalEvent;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPortalListener implements Listener {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final Cache<UUID, Boolean> portalEnterCache = CacheBuilder.newBuilder()
            .expireAfterWrite(3, TimeUnit.SECONDS)
            .build();

    @EventHandler(ignoreCancelled = true)
    public void onPortalEnter(EntityPortalEnterEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        final ProtocolServerType serverType = INSTANCE.getServerType();
        if (serverType == ProtocolServerType.LOBBY) {
            if (event.getLocation().getBlock().getType() != Material.END_PORTAL) return;
        } else if (serverType != ProtocolServerType.NETHER ||
                !WorldManagerConfig.SPAWN_LOCATION.get().getWorld().equals(player.getWorld())) {
            return;
        }

        final UUID playerId = player.getUniqueId();
        if (portalEnterCache.getIfPresent(playerId) != null) return;

        event.setCancelled(true);
        portalEnterCache.put(playerId, true);

        if (serverType == ProtocolServerType.NETHER) {
            teleportManager.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
            return;
        }

        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);
        taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final boolean hasPlanet = INSTANCE.getPlanetDataManager().get(planetId, false) != null;
            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                if (player.isOnline())
                    player.performCommand(hasPlanet ? "planet go" : "planet create default");
            }));
        }));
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
}
