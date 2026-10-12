package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.border.PlanetBorderOutline;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;
import java.util.function.Consumer;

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
    private static final double SWEPT_CHECK_DISTANCE_SQUARED = 0.25 * 0.25;
    private static final Map<UUID, PlanetBorderListener> BY_WORLD = new ConcurrentHashMap<>();

    private static final Listener MOVE_LISTENER = new Listener() {
        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
        public void onMove(@NotNull PlayerMoveEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getPlayer().getWorld().getUID());
            if (listener != null)
                listener.handleMove(event);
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
        if (to == null || (from.getX() == to.getX() && from.getZ() == to.getZ()))
            return;

        final Player player = event.getPlayer();
        final var data = this.planetInstance.getPlanetData();
        if (!this.planetInstance.getOnlineMembers().contains(player.getUniqueId())
                && !data.getVisitors().contains(player))
            return;

        final PlanetBorder border = this.planetInstance.getBorder();
        final PlanetBorderOutline outline = border.outline();
        final double dx = to.getX() - from.getX();
        final double dz = to.getZ() - from.getZ();

        // Fast path for ordinary movement; larger steps also test the path
        // between endpoints to prevent skipping across thin corners.
        if (dx * dx + dz * dz <= SWEPT_CHECK_DISTANCE_SQUARED
                && outline.contains(to.getX(), to.getZ(), PLAYER_RADIUS)
                && footprintInside(border, to.getX(), to.getZ()))
            return;

        final PlanetBorderOutline.Point safe = outline.constrain(
                from.getX(), from.getZ(), to.getX(), to.getZ(), PLAYER_RADIUS
        );
        // The outline can take a sub-block visual shortcut across a tight
        // corner. Actual access must still respect exact unlocked columns.
        final PlanetBorderOutline.Point exact = exactSweep(
                border, from.getX(), from.getZ(), safe.x(), safe.z()
        );
        final double targetX = exact.x();
        final double targetZ = exact.z();

        if (targetX == to.getX() && targetZ == to.getZ())
            return;

        final Location corrected = to.clone();
        corrected.setX(targetX);
        corrected.setZ(targetZ);
        event.setTo(corrected);
    }

    /**
     * Reject movement crossing locked columns even if a smoothed visual
     * segment shortcuts a sharp corner. This runs only after the fast path.
     */
    private static @NotNull PlanetBorderOutline.Point exactSweep(
            @NotNull PlanetBorder border,
            double fromX, double fromZ, double toX, double toZ
    ) {
        final double dx = toX - fromX;
        final double dz = toZ - fromZ;
        final int steps = Math.max(1, (int) Math.ceil(Math.hypot(dx, dz) / 0.25));
        double lastX = fromX;
        double lastZ = fromZ;

        for (int step = 1; step <= steps; step++) {
            final double ratio = (double) step / steps;
            final double x = fromX + ratio * dx;
            final double z = fromZ + ratio * dz;
            if (!footprintInside(border, x, z))
                return new PlanetBorderOutline.Point(lastX, lastZ);
            lastX = x;
            lastZ = z;
        }

        return new PlanetBorderOutline.Point(toX, toZ);
    }

    /** The four corners of the player's hitbox must remain in unlocked columns. */
    private static boolean footprintInside(@NotNull PlanetBorder border, double x, double z) {
        final double radius = PLAYER_RADIUS;
        return border.contains(x - radius, z - radius)
                && border.contains(x - radius, z + radius)
                && border.contains(x + radius, z - radius)
                && border.contains(x + radius, z + radius);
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
        // Loading and unloading a planet may originate on a worker thread.
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(INSTANCE, this::updateRegistration);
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
