package com.planetrealms.skyblock.player.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.menu.config.MenuConfig;
import com.planetrealms.skyblock.menu.gui.MenuGUI;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.config.PlanetGlobalConfig;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.skyblock.world.WorldManagerConfig;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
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
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());

        final ProtocolServerType serverType = INSTANCE.getServerType();
        if (serverType == ProtocolServerType.LOBBY) {
            taskScheduler.schedule(Tasks.async(INSTANCE, ctx ->
                    planetManager.runActionLocalOrRemoteSync(
                            "spawn_portal",
                            player,
                            playerPlanetId,
                            planetInstance -> this.executePlanetGo(prPlayer, INSTANCE.getServerId(), playerPlanetId),
                            (server, remotePlanetData) -> this.executePlanetGo(prPlayer, server, playerPlanetId),
                            () -> {
                                // No planet found, we can execute /planet create.
                                final MenuConfig menuConfig = INSTANCE.getMenuConfigManager().getOrThrow(PlanetGlobalConfig.PLANET_CREATION_MENU.get());

                                player.setVelocity(player.getLocation().getDirection().multiply(-1.25));
                                // can't immediately open a menu cuz of the portal
                                this.taskScheduler.schedule(Tasks.later(INSTANCE, 10L, ctx2 -> new MenuGUI(prPlayer, menuConfig).show(player)));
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

    private void executePlanetGo(@NotNull PRPlayer player, @NotNull String server, @NotNull UUID planetId) {
        remotePlanetManager.joinRemotePlanet(player, server, planetId, null);
    }
}
