package com.planetrealms.skyblock.planet.listener;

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
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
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
    // Never add artificial inward velocity after touching the wall.
    // Avoid sending repeated velocity packets, especially while falling.
    private static final int HORIZONTAL_VELOCITY_COOLDOWN_TICKS = 5;
    private static final double OUTWARD_VELOCITY_EPSILON = 0.001;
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
    private final Map<UUID, Integer> lastVelocityCancelTick = new HashMap<>();
    private volatile boolean requested;
    private boolean registered;

    private void handleMove(@NotNull PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent) return;

        final Location from = event.getFrom();
        final Location to = event.getTo();
        final PlanetBorderOutline outline = this.planetInstance.getBorder().getOutline();
        final boolean fromInside = outline.contains(from.getX(), from.getZ(), PLAYER_RADIUS);
        final boolean toInside = outline.contains(to.getX(), to.getZ(), PLAYER_RADIUS);

        // If the player was already beyond the edge (lag, world reload,
        // external teleport or a newly locked region), they need a one-time
        // positional recovery. Always accept movement BACK into the planet.
        if (!fromInside) {
            if (toInside) return;
            final PlanetBorderOutline.Point recovered = outline.recover(to.getX(), to.getZ(), PLAYER_RADIUS);
            this.correctHorizontal(event, recovered);
            this.cancelOutwardVelocity(event, recovered, to);
            return;
        }

        final double dx = to.getX() - from.getX();
        final double dz = to.getZ() - from.getZ();
        if (dx == 0 && dz == 0) return;

        // Normal motion stays untouched, including jumping or free-falling
        // next to the border. Swept tests prevent skipping across a thin edge.
        if (toInside && dx * dx + dz * dz <= SWEPT_CHECK_DISTANCE_SQUARED)
            return;

        final PlanetBorderOutline.Point safe = outline.constrain(
                from.getX(), from.getZ(), to.getX(), to.getZ(), PLAYER_RADIUS
        );
        if (safe.x() == to.getX() && safe.z() == to.getZ()) return;

        // This is necessary for client-directed walking input: cancelling
        // velocity alone does not prevent a client from sending an out-of-bounds
        // position. Only X/Z are corrected; Y, pitch and yaw remain from 'to'.
        this.correctHorizontal(event, safe);
        this.cancelOutwardVelocity(event, safe, to);
    }

    /**
     * Restrict only X/Z and keep the client-provided falling/jumping Y.
     */
    private void correctHorizontal(@NotNull PlayerMoveEvent event,
                                   @NotNull PlanetBorderOutline.Point safe
    ) {
        final Location corrected = event.getTo().clone();
        corrected.setX(safe.x());
        corrected.setZ(safe.z());
        event.setTo(corrected);
    }

    /**
     * Cancel the outward horizontal component, never replace it with an
     * inward push. While airborne we avoid setVelocity entirely: Bukkit
     * sends a full XYZ velocity packet, which can repeatedly resynchronize
     * gravity and produce the sticky/floating effect reported at the border.
     * Horizontal positional clamping above still prevents entering locked land.
     */
    private void cancelOutwardVelocity(
            @NotNull PlayerMoveEvent event,
            @NotNull PlanetBorderOutline.Point safe,
            @NotNull Location attempted
    ) {
        final var player = event.getPlayer();
        if (!player.isOnGround()) return;

        double normalX = safe.x() - attempted.getX();
        double normalZ = safe.z() - attempted.getZ();
        final double normalSquared = normalX * normalX + normalZ * normalZ;
        if (normalSquared <= 1.0E-12) return;

        final double invLength = 1.0 / Math.sqrt(normalSquared);
        normalX *= invLength;
        normalZ *= invLength;

        final Vector velocity = player.getVelocity();
        final double inward = velocity.getX() * normalX + velocity.getZ() * normalZ;
        if (inward >= -OUTWARD_VELOCITY_EPSILON) return;

        final int tick = Bukkit.getCurrentTick();
        final Integer previous = this.lastVelocityCancelTick.get(player.getUniqueId());
        if (previous != null && tick - previous < HORIZONTAL_VELOCITY_COOLDOWN_TICKS)
            return;

        this.lastVelocityCancelTick.put(player.getUniqueId(), tick);
        velocity.setX(velocity.getX() - inward * normalX);
        velocity.setZ(velocity.getZ() - inward * normalZ);
        // Keep the original Y, and never add an artificial positive normal.
        player.setVelocity(velocity);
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

    // FIXME: BlockTracker only emits BlockChangeEvent for tracked (player-placed) blocks, so border
    //  protection here has blind spots for untracked/non-player changes:
    //  - Pistons (BlockPistonExtendEvent / BlockPistonRetractEvent): untracked blocks (natural terrain,
    //    cobble gen, melons/pumpkins, slime arms pulling across the edge) can be pushed/pulled past the border.
    //  - Liquids (BlockFromToEvent only fires for DRAGON_EGG in BlockTracker), tree growth (StructureGrowEvent),
    //    explosions (EntityExplodeEvent / BlockExplodeEvent), and dispensers (BlockDispenseEvent).
    //  - BlockMultiPlaceEvent: PlayerPlanetPlaceBlockListener only checks event.getBlockPlaced() at LOW,
    //    so PlayerPlanetBlockPlaceEvent & addPlayerOwnedBlock run before BlockTracker cancels the second half.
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
                INSTANCE.registerListener(MOVE_LISTENER);
                BlockTrackerAPI.registerBlockChangeCallback(BLOCK_CALLBACK);
            }
            BY_WORLD.put(worldId, this);
        } else {
            BY_WORLD.remove(worldId, this);
            if (BY_WORLD.isEmpty()) {
                INSTANCE.unregisterListener(MOVE_LISTENER);
                BlockTrackerAPI.unregisterBlockChangeCallback(BLOCK_CALLBACK);
            }
        }

        this.registered = this.requested;
        if (!this.registered)
            this.lastVelocityCancelTick.clear();
    }
}
