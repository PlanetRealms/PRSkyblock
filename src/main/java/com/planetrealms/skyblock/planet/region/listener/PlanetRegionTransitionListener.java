package com.planetrealms.skyblock.planet.region.listener;

import org.jetbrains.annotations.NotNullByDefault;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.event.PlanetPlayerRegionEnterEvent;
import com.planetrealms.skyblock.planet.region.event.PlanetPlayerRegionLeaveEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.event.PRPlayerQuitEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Publishes region transitions after movement and border validation.
 */
@PRListener
@NotNullByDefault
public final class PlanetRegionTransitionListener implements Listener {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final Map<UUID, RegionVisit> regionsByPlayer = new HashMap<>();

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent) return;
        final Location from = event.getFrom();
        final @Nullable Location to = event.getTo();
        if (to == null) return;
        if (Objects.equals(from.getWorld(), to.getWorld()) && from.getBlockX() == to.getBlockX() && from.getBlockZ() == to.getBlockZ())
            return;
        this.update(event.getPlayer(), to);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        final @Nullable Location destination = event.getTo();
        if (destination != null)
            this.update(event.getPlayer(), destination);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        // The join handler may teleport asynchronously after login.
        this.checkAfter(event.getPlayer(), 40L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        this.checkAfter(event.getPlayer(), 1L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PRPlayerQuitEvent event) {
        this.leaveRegion(event.getPlayer());
    }

    private void checkAfter(Player player, long ticks) {
        INSTANCE.getTaskScheduler().schedule(Tasks.later(
                INSTANCE,
                ticks,
                _ -> {
                    if (player.isOnline())
                        this.update(player, player.getLocation());
                }
        ));
    }

    private void update(Player player, Location destination) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    "Player " + player.getName() + " (" + player.getUniqueId() + ") has no PRPlayer data in cache when checking region transition. This should not happen."
            );
            return;
        }
        
        final World world = destination.getWorld();
        final PlanetInstance planet = world == null
                ? null
                : INSTANCE.getPlanetManager().getInstanceFromWorld(world.getName());
        if (planet == null || !planet.getWorldInstance().getBukkitWorld().equals(world)) {
            this.leaveRegion(prPlayer);
            return;
        }

        final var data = planet.getPlanetData();
        final PlanetRegionConfig region = data.getPlanetConfig().regionsConfig()
                .regionAt(destination.getBlockX(), destination.getBlockZ());
        if (region == null || !data.getUnlockedRegions().contains(region.id())) {
            this.leaveRegion(prPlayer);
            return;
        }

        final UUID playerId = player.getUniqueId();
        final RegionVisit previous = this.regionsByPlayer.get(playerId);
        if (previous != null && previous.planet() == planet && previous.region().id().equals(region.id()))
            return;

        final RegionVisit current = new RegionVisit(planet, region);
        this.regionsByPlayer.put(playerId, current);
        if (previous != null) {
            new PlanetPlayerRegionLeaveEvent(previous.planet(), prPlayer, previous.region(), true).callEvent();
            // A leave handler can trigger another teleport during dispatch.
            if (this.regionsByPlayer.get(playerId) != current) return;
        }
        new PlanetPlayerRegionEnterEvent(planet, prPlayer, region, destination).callEvent();
    }

    private void leaveRegion(PRPlayer player) {
        final RegionVisit previous = this.regionsByPlayer.remove(player.getPlayerId());
        if (previous != null)
            new PlanetPlayerRegionLeaveEvent(previous.planet(), player, previous.region(), false).callEvent();
    }

    private record RegionVisit(PlanetInstance planet, PlanetRegionConfig region) {
    }
}
