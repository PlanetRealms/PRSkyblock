package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.border.PlanetBorderOutline;
import com.planetrealms.toolkit.task.Tasks;
import dev.krakenied.blocktracker.BlockTrackerAPI;
import dev.krakenied.blocktracker.event.BlockChangeEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;
import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Restricts player movement to the visible planet outline, while keeping
 * block permissions tied to the exact configured region.
 *
 * <p>One global movement listener and block callback serve all loaded planets.
 * Events are dispatched by world instead of checking every planet in turn.</p>
 */
@RequiredArgsConstructor
public final class PlanetBorderListener {
    private static final double PLAYER_RADIUS = 0.43;
    private static final double BORDER_PUSH_SPEED = 0.03;
    private static final double SWEPT_CHECK_DISTANCE_SQUARED = 0.25 * 0.25;
    private static final Map<UUID, PlanetBorderListener> BY_WORLD = new ConcurrentHashMap<>();

    private static final Listener MOVE_LISTENER = new Listener() {
        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
        public void onMove(@NotNull PlayerMoveEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getPlayer().getWorld().getUID());
            if (listener != null)
                listener.handleMove(event);
        }

        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
        public void onTeleport(@NotNull PlayerTeleportEvent event) {
            final Location destination = event.getTo();
            if (destination.getWorld() == null) return;

            final PlanetBorderListener listener = BY_WORLD.get(destination.getWorld().getUID());
            if (listener != null)
                listener.handleTeleport(event);
        }
    };

    private static final Consumer<BlockChangeEvent> BLOCK_CALLBACK = event -> {
        final PlanetBorderListener listener = BY_WORLD.get(event.getBlock().getWorld().getUID());
        if (listener != null)
            listener.onBlockChange(event);
    };

    private final @NotNull PlanetInstance planetInstance;
    private volatile boolean requested;
    private boolean registered;

    private void handleMove(@NotNull PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent) return;

        final Location from = event.getFrom();
        final Location to = event.getTo();
        if (from.getX() == to.getX() && from.getZ() == to.getZ())
            return;

        // All occupants of the planet world are subject to its boundaries.
        // Membership/visitor caches can lag behind teleports and proxy joins.
        final PlanetBorderOutline outline = this.planetInstance.getBorder().getOutline();
        final double dx = to.getX() - from.getX();
        final double dz = to.getZ() - from.getZ();

        // Fast path for ordinary movement; larger steps also test the path
        // between endpoints to prevent skipping across thin corners.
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
        this.pushInside(event, safe, to);
    }

    /**
     * Removes only the horizontal velocity component pushing through the
     * boundary and replaces it with a very small inward component.
     *
     * <p>Tangential and vertical velocity are preserved so falling along the
     * border is unaffected and repeated collisions cannot build speed.</p>
     */
    private void pushInside(
            @NotNull PlayerMoveEvent event,
            @NotNull PlanetBorderOutline.Point safe,
            @NotNull Location attempted
    ) {
        double normalX = safe.x() - attempted.getX();
        double normalZ = safe.z() - attempted.getZ();
        final double lengthSquared = normalX * normalX + normalZ * normalZ;
        if (lengthSquared <= 1.0E-12)
            return;

        final double inverseLength = 1.0 / Math.sqrt(lengthSquared);
        normalX *= inverseLength;
        normalZ *= inverseLength;

        final Vector velocity = event.getPlayer().getVelocity();
        final double inwardSpeed = velocity.getX() * normalX + velocity.getZ() * normalZ;
        if (inwardSpeed >= BORDER_PUSH_SPEED)
            return;

        final double adjustment = BORDER_PUSH_SPEED - inwardSpeed;
        velocity.setX(velocity.getX() + normalX * adjustment);
        velocity.setZ(velocity.getZ() + normalZ * adjustment);
        event.getPlayer().setVelocity(velocity);
    }

    /**
     * A teleport is not a normal movement sweep. Clamp its destination at the
     * time of teleport so portals and plugin teleports cannot enter locked land.
     */
    private void handleTeleport(@NotNull PlayerTeleportEvent event) {
        final Location destination = event.getTo();

        final PlanetBorderOutline outline = this.planetInstance.getBorder().getOutline();
        if (outline.contains(destination.getX(), destination.getZ(), PLAYER_RADIUS))
            return;

        final PlanetBorderOutline.Point safe = outline.recover(destination.getX(), destination.getZ(), PLAYER_RADIUS);
        final Location corrected = destination.clone();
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
                        || !this.planetInstance.contains(destination)
                )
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
        // Loading and unloading a planet may originate on a worker thread.
        if (!Bukkit.isPrimaryThread()) {
            this.planetInstance.getPlanetScheduler().schedule(
                    "planet_border_update_registration",
                    Tasks.sync(INSTANCE, _ -> this.updateRegistration())
            );
            return;
        }

        if (this.requested == this.registered) return;

        final UUID worldId = this.planetInstance.getWorldInstance().getBukkitWorld().getUID();
        if (this.requested) {
            if (BY_WORLD.isEmpty()) {
                Bukkit.getPluginManager().registerEvents(MOVE_LISTENER, INSTANCE);
                BlockTrackerAPI.registerBlockChangeCallback(BLOCK_CALLBACK);
            }
            BY_WORLD.put(worldId, this);
        } else {
            BY_WORLD.remove(worldId, this);
            if (BY_WORLD.isEmpty()) {
                HandlerList.unregisterAll(MOVE_LISTENER);
                BlockTrackerAPI.unregisterBlockChangeCallback(BLOCK_CALLBACK);
            }
        }

        this.registered = this.requested;
    }
}
