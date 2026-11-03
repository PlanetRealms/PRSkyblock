package com.planetrealms.skyblock.player.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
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
    private final PRSounds sounds = INSTANCE.getSounds();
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
        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);
        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

        if (portalType == PortalType.END_GATEWAY || portalType == PortalType.ENDER) {
            if (targetServer == null) {
                player.performCommand("planet create default");
                return;
            }

            taskScheduler.schedule(Tasks.async(INSTANCE, _ ->
                    planetManager.runActionLocalOrRemoteSync(
                            "end_portal_enter",
                            player,
                            planetId,
                            planet -> planet.joinPlayer(player, null),
                            (server, _) -> remotePlanetManager.joinRemotePlanet(player, server, planetId, null),
                            () -> {
                            },
                            true
                    )
            ));
        } else if (portalType == PortalType.NETHER) {
            if (INSTANCE.getServerType() == ProtocolServerType.NETHER) {
                teleportManager.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
                return;
            }
            
            final RemotePlanetData remotePlanetData = targetServer == null
                    ? null
                    : remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);

            if (remotePlanetData == null || !remotePlanetData.getUnlockedRegions().contains(remotePlanetData.getPlanetConfig().regionsConfig().getNetherRegion())) {
                player.sendMessage(ColorUtils.color(PRMessages.PLANET_NETHER_NOT_UNLOCKED.get()));
                sounds.get("planet-nether-not-unlocked").play(player);
                return;
            }

            teleportManager.teleportToServerSpawn(player, ProtocolServerType.NETHER);
        }
    }

    @EventHandler(ignoreCancelled = true)
    private void onPortalExit(EntityPortalExitEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        portalEnterCache.invalidate(player.getUniqueId());
    }
}
