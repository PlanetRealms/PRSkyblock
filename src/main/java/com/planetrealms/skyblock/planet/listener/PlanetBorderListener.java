package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.border.PlanetBorderOutline;
import dev.krakenied.blocktracker.BlockTrackerAPI;
import dev.krakenied.blocktracker.event.BlockChangeEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Restricts player movement to the visible planet outline and block changes
 * to the exact configured X/Z region.
 */
@RequiredArgsConstructor
public final class PlanetBorderListener implements Listener {
    private static final double PLAYER_RADIUS = 0.43;
    private static final double SWEPT_CHECK_DISTANCE_SQUARED = 0.25 * 0.25;

    private final @NotNull PlanetInstance planetInstance;
    private final @NotNull Consumer<BlockChangeEvent> blockChangeCallback = this::onBlockChange;

    private volatile boolean requested;
    private boolean registered;

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onPlayerMove(@NotNull PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent) return;

        final Location from = event.getFrom();
        final Location to = event.getTo();
        if (to == null || (from.getX() == to.getX() && from.getZ() == to.getZ()))
            return;

        final Player player = event.getPlayer();
        if (!player.getWorld().equals(this.planetInstance.getWorldInstance().getBukkitWorld()))
            return;

        final var data = this.planetInstance.getPlanetData();
        if (!this.planetInstance.getOnlineMembers().contains(player.getUniqueId())
                && !data.getVisitors().contains(player))
            return;

        final PlanetBorderOutline outline = this.planetInstance.getBorder().outline();
        final double dx = to.getX() - from.getX();
        final double dz = to.getZ() - from.getZ();

        // Fast path for ordinary moves inside the wall. Long movements check
        // the swept path so an unusual velocity cannot skip across corners.
        if (dx * dx + dz * dz <= SWEPT_CHECK_DISTANCE_SQUARED
                && outline.contains(to.getX(), to.getZ(), PLAYER_RADIUS))
            return;

        final PlanetBorderOutline.Point safe = outline.constrain(
                from.getX(), from.getZ(), to.getX(), to.getZ(), PLAYER_RADIUS
        );
        if (safe.x() == to.getX() && safe.z() == to.getZ())
            return;

        final Location corrected = to.clone();
        corrected.setX(safe.x());
        corrected.setZ(safe.z());
        event.setTo(corrected);
    }

    private void onBlockChange(@NotNull BlockChangeEvent event) {
        if (!event.isCancellationSupported()) return;

        final Block block = event.getBlock();
        switch (event.getChangeType()) {
            case CREATED, REMOVED -> {
                if (!this.planetInstance.contains(block))
                    event.setCancelled(true);
            }
            case MOVED -> {
                final Block destination = event.getDestinationBlock();
                if (!this.planetInstance.contains(block)
                        || destination == null
                        || !this.planetInstance.contains(destination))
                    event.setCancelled(true);
            }
        }
    }

    public void register() {
        this.requested = true;
        this.updateRegistration();
    }

    public void unregister() {
        this.requested = false;
        this.updateRegistration();
    }

    private void updateRegistration() {
        // Planet creation/shutdown can originate from asynchronous callbacks.
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(INSTANCE, this::updateRegistration);
            return;
        }

        if (this.requested == this.registered) return;

        if (this.requested) {
            Bukkit.getPluginManager().registerEvents(this, INSTANCE);
            BlockTrackerAPI.registerBlockChangeCallback(this.blockChangeCallback);
        } else {
            HandlerList.unregisterAll(this);
            BlockTrackerAPI.unregisterBlockChangeCallback(this.blockChangeCallback);
        }
        this.registered = this.requested;
    }
}
