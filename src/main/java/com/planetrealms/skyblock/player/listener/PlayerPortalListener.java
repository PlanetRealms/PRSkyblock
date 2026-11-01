package com.planetrealms.skyblock.player.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.PortalType;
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
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final Cache<UUID, Boolean> portalEnterCache = CacheBuilder.newBuilder()
            .expireAfterWrite(3, TimeUnit.SECONDS)
            .build();

    @EventHandler(ignoreCancelled = true)
    public void onPortalEnter(EntityPortalEnterEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        final UUID playerId = player.getUniqueId();
        if (portalEnterCache.getIfPresent(playerId) != null) return;

        portalEnterCache.put(player.getUniqueId(), true);
        event.setCancelled(true);

        final var portalType = event.getPortalType();
        if (portalType == PortalType.END_GATEWAY || portalType == PortalType.ENDER) {
            final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);
            if (planetId == null) {
                player.performCommand("planet create default");
                return;
            }

            taskScheduler.schedule(Tasks.async(INSTANCE, _ ->
                    planetManager.runActionLocalOrRemoteSync(
                            "portal_enter",
                            player,
                            planetId,
                            planet -> planet.joinPlayer(player, null),
                            (server, _) -> remotePlanetManager.joinRemotePlanet(player, server, planetId, null),
                            () -> {},
                            true
                    )
            ));
        } else if (portalType ==  PortalType.NETHER) {
            // FIXME handling of nether portal needed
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
}
