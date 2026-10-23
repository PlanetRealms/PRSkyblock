package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.border.PlanetBorderOutline;
import com.planetrealms.toolkit.task.Tasks;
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
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * A soft, server-side force field around unlocked planet regions.
 * Only horizontal velocity is pushed at contact; ordinary movement and
 * gravity are not position-clamped. A rare escape is recovered separately.
 */
@RequiredArgsConstructor
public final class PlanetBorderListener {
    private static final double PLAYER_RADIUS = 0.30;
    private static final double PUSH_SPEED = 0.18;
    private static final int PUSH_COOLDOWN_TICKS = 8;
    private static final double RECOVERY_DISTANCE = 2.0;
    private static final double SWEPT_CHECK_DISTANCE_SQUARED = 0.5 * 0.5;
    private static final Map<UUID, PlanetBorderListener> BY_WORLD = new ConcurrentHashMap<>();

    private static final Listener MOVE_LISTENER = new Listener() {
        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
        public void onMove(@NotNull PlayerMoveEvent event) {
            if (event instanceof PlayerTeleportEvent) return;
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

        @EventHandler
        public void onWorldChange(PlayerChangedWorldEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getFrom().getUID());
            if (listener != null)
                listener.forget(event.getPlayer().getUniqueId());
        }

        @EventHandler
        public void onQuit(PlayerQuitEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getPlayer().getWorld().getUID());
            if (listener != null)
                listener.forget(event.getPlayer().getUniqueId());
        }
    };

    private static final Consumer<BlockChangeEvent> BLOCK_CALLBACK = event -> {
        final PlanetBorderListener listener = BY_WORLD.get(event.getBlock().getWorld().getUID());
        if (listener != null)
            listener.onBlockChange(event);
    };

    private final @NotNull PlanetInstance planetInstance;
    private final Map<UUID, Location> lastSafe = new HashMap<>();
    private final Map<UUID, Integer> lastPushTick = new HashMap<>();
    private final Set<UUID> pushedWhileAirborne = new HashSet<>();
    private volatile boolean requested;
    private boolean registered;

    private void handleMove(@NotNull PlayerMoveEvent event) {
        final Location from = event.getFrom();
        final Location to = event.getTo();
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();
        final PlanetBorderOutline outline = planetInstance.getBorder().getOutline();
        final boolean fromInside = outline.contains(from.getX(), from.getZ(), PLAYER_RADIUS);
        final boolean toInside = outline.contains(to.getX(), to.getZ(), PLAYER_RADIUS);

        if (player.isOnGround())
            pushedWhileAirborne.remove(playerId);

        if (fromInside && toInside) {
            // A very fast movement should not skip across a narrow locked gap.
            // Normal walking never takes this path.
            if (crossesLocked(outline, from, to)) {
                final Location corrected = to.clone();
                corrected.setX(from.getX());
                corrected.setZ(from.getZ());
                event.setTo(corrected);
                lastSafe.put(playerId, corrected);
                return;
            }
            lastSafe.put(playerId, to.clone());
            return;
        }

        if (toInside) {
            lastSafe.put(playerId, to.clone());
            return;
        }

        if (tooFarOutside(to.getX(), to.getZ())) {
            final Location safe = recover(to, lastSafe.get(playerId));
            event.setTo(safe);
            lastSafe.put(playerId, safe.clone());
            lastPushTick.remove(playerId);
            pushedWhileAirborne.remove(playerId);
            return;
        }

        if (fromInside) {
            // Resolve axis by axis against the exact region footprint, so
            // hitting an east/west wall preserves north/south movement.
            double nx = !outline.contains(to.getX(), from.getZ(), PLAYER_RADIUS)
                    ? Math.signum(from.getX() - to.getX()) : 0;
            double nz = !outline.contains(from.getX(), to.getZ(), PLAYER_RADIUS)
                    ? Math.signum(from.getZ() - to.getZ()) : 0;

            if (nx == 0 && nz == 0) {
                // Diagonal corner: both axis moves are legal separately.
                nx = from.getX() - to.getX();
                nz = from.getZ() - to.getZ();
            }
            push(player, nx, nz);
        } else if (player.isOnGround()) {
            // Grounded players can be gently redirected again after cooldown.
            // While airborne, NEVER repeatedly reset the client's gravity.
            final PlanetBorderOutline.Point safe = outline.recover(
                    to.getX(), to.getZ(), PLAYER_RADIUS);
            push(player, safe.x() - to.getX(), safe.z() - to.getZ());
        }
    }

    private static boolean crossesLocked(PlanetBorderOutline outline, Location from, Location to) {
        final double dx = to.getX() - from.getX();
        final double dz = to.getZ() - from.getZ();
        final double distanceSquared = dx * dx + dz * dz;
        if (distanceSquared <= SWEPT_CHECK_DISTANCE_SQUARED) return false;

        final int steps = (int) Math.ceil(Math.sqrt(distanceSquared) / 0.25);
        if (steps > 64) return true;

        for (int i = 1; i < steps; i++) {
            final double t = (double) i / steps;
            if (!outline.contains(from.getX() + dx * t, from.getZ() + dz * t, PLAYER_RADIUS))
                return true;
        }
        return false;
    }

    /**
     * Change only the inward normal component of horizontal velocity.
     * A single airborne push may slightly resync motion, but repeated
     * velocity packets (the previous floating bug) are explicitly avoided.
     */
    private void push(Player player, double nx, double nz) {
        final double length = Math.hypot(nx, nz);
        if (length < 1.0E-6) return;

        final UUID playerId = player.getUniqueId();
        if (!player.isOnGround() && pushedWhileAirborne.contains(playerId))
            return;

        final int tick = Bukkit.getCurrentTick();
        final Integer previous = lastPushTick.get(playerId);
        if (previous != null && tick - previous < PUSH_COOLDOWN_TICKS)
            return;

        nx /= length;
        nz /= length;

        final Vector velocity = player.getVelocity();
        final double inward = velocity.getX() * nx + velocity.getZ() * nz;
        if (inward >= PUSH_SPEED) return;

        velocity.setX(velocity.getX() + (PUSH_SPEED - inward) * nx);
        velocity.setZ(velocity.getZ() + (PUSH_SPEED - inward) * nz);
        // Y is deliberately preserved (no artificial lifting or slowing).
        player.setVelocity(velocity);

        lastPushTick.put(playerId, tick);
        if (!player.isOnGround())
            pushedWhileAirborne.add(playerId);
    }

    /**
     * Horizontal distance to the actual owned columns, not to the rendered
     * (potentially simplified) wall. A bounded 7x7 check is sufficient for
     * the two-block tolerance.
     */
    private boolean tooFarOutside(double x, double z) {
        final PlanetBorder border = planetInstance.getBorder();
        final int cx = (int) Math.floor(x), cz = (int) Math.floor(z);
        for (int bx = cx - 3; bx <= cx + 3; bx++) {
            for (int bz = cz - 3; bz <= cz + 3; bz++) {
                if (!border.contains(bx, bz)) continue;
                final double dx = Math.max(0, Math.max(bx - x, x - (bx + 1.0)));
                final double dz = Math.max(0, Math.max(bz - z, z - (bz + 1.0)));
                if (dx * dx + dz * dz <= RECOVERY_DISTANCE * RECOVERY_DISTANCE)
                    return false;
            }
        }
        return true;
    }

    private Location recover(Location attempted, @Nullable Location previous) {
        final PlanetBorderOutline outline = planetInstance.getBorder().getOutline();
        final PlanetBorderOutline.Point point = outline.recover(
                attempted.getX(), attempted.getZ(), PLAYER_RADIUS);
        final Location safe = attempted.clone();
        safe.setX(point.x());
        safe.setZ(point.z());

        // Continue falling at the current height where possible.
        final var world = safe.getWorld();
        if ((!world.getBlockAt(safe).isPassable()
                || !world.getBlockAt(safe.clone().add(0, 1, 0)).isPassable())
                && previous != null
                && previous.getWorld() == world
                && outline.contains(previous.getX(), previous.getZ(), PLAYER_RADIUS)) {
            safe.setX(previous.getX());
            safe.setY(previous.getY());
            safe.setZ(previous.getZ());
        }
        return safe;
    }

    private void handleTeleport(@NotNull PlayerTeleportEvent event) {
        final Location destination = event.getTo();
        final PlanetBorderOutline outline = planetInstance.getBorder().getOutline();

        if (!outline.contains(destination.getX(), destination.getZ(), PLAYER_RADIUS))
            event.setTo(recover(destination, lastSafe.get(event.getPlayer().getUniqueId())));

        final UUID id = event.getPlayer().getUniqueId();
        lastSafe.put(id, event.getTo().clone());
        lastPushTick.remove(id);
        pushedWhileAirborne.remove(id);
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

    private void forget(UUID playerId) {
        lastSafe.remove(playerId);
        lastPushTick.remove(playerId);
        pushedWhileAirborne.remove(playerId);
    }

    public void refreshBorder() {
        lastSafe.clear();
        lastPushTick.clear();
        pushedWhileAirborne.clear();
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
            refreshBorder();
        }

        this.registered = this.requested;
    }
}
