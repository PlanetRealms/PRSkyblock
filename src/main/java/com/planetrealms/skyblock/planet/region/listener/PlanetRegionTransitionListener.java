package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.event.PlayerPlanetRegionEnterEvent;
import com.planetrealms.skyblock.planet.region.event.PlayerPlanetRegionLeaveEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Publishes region transitions after movement and border validation.
 */
@PRListener
public final class PlanetRegionTransitionListener implements Listener {
    private final Map<UUID, RegionVisit> regionsByPlayer = new HashMap<>();

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent) return;
        final Location from = event.getFrom();
        final Location to = event.getTo();
        if (to == null || (Objects.equals(from.getWorld(), to.getWorld())
                && from.getBlockX() == to.getBlockX()
                && from.getBlockZ() == to.getBlockZ()))
            return;
        this.update(event.getPlayer(), to);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        final Location destination = event.getTo();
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
    public void onQuit(PlayerQuitEvent event) {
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
        final World world = destination.getWorld();
        final PlanetInstance planet = world == null
                ? null
                : INSTANCE.getPlanetManager().getInstanceFromWorld(world.getName());
        if (planet == null || !planet.getWorldInstance().getBukkitWorld().equals(world)) {
            this.leaveRegion(player);
            return;
        }

        final var data = planet.getPlanetData();
        final PlanetRegionConfig region = data.getPlanetConfig().regionsConfig()
                .regionAt(destination.getBlockX(), destination.getBlockZ());
        if (region == null || !data.getUnlockedRegions().contains(region.id())) {
            this.leaveRegion(player);
            return;
        }

        final UUID playerId = player.getUniqueId();
        final RegionVisit previous = this.regionsByPlayer.get(playerId);
        if (previous != null && previous.planet() == planet && previous.region().id().equals(region.id()))
            return;

        final RegionVisit current = new RegionVisit(planet, region);
        this.regionsByPlayer.put(playerId, current);
        if (previous != null) {
            new PlayerPlanetRegionLeaveEvent(player, previous.planet(), previous.region(), true).callEvent();
            // A leave handler can trigger another teleport during dispatch.
            if (this.regionsByPlayer.get(playerId) != current) return;
        }
        new PlayerPlanetRegionEnterEvent(player, planet, region, destination).callEvent();
    }

    private void leaveRegion(Player player) {
        final RegionVisit previous = this.regionsByPlayer.remove(player.getUniqueId());
        if (previous != null)
            new PlayerPlanetRegionLeaveEvent(player, previous.planet(), previous.region(), false).callEvent();
    }

    private record RegionVisit(PlanetInstance planet, PlanetRegionConfig region) {
    }
}
