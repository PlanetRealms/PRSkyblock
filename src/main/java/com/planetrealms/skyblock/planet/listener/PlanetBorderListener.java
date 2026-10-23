package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.border.PlanetBorderFakeBlocks;
import com.planetrealms.skyblock.planet.border.PlanetBorderOutline;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.Tasks;
import dev.krakenied.blocktracker.BlockTrackerAPI;
import dev.krakenied.blocktracker.event.BlockChangeEvent;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * The client collides with fake barrier blocks. The server only corrects
 * movement after a genuine escape; ordinary wall contact is never clamped.
 * Real block-edit permissions still use the precise unlocked region border.
 */
public final class PlanetBorderListener {
    private static final double PLAYER_RADIUS = 0.30;
    private static final double RECOVERY_DISTANCE = 2.0;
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

            final PlanetBorderListener old = BY_WORLD.get(event.getFrom().getWorld().getUID());
            if (old != null && event.getFrom().getWorld() != destination.getWorld())
                old.forget(event.getPlayer().getUniqueId());

            final PlanetBorderListener next = BY_WORLD.get(destination.getWorld().getUID());
            if (next != null)
                next.handleTeleport(event);
        }

        @EventHandler
        public void onWorldChange(PlayerChangedWorldEvent event) {
            final PlanetBorderListener old = BY_WORLD.get(event.getFrom().getUID());
            if (old != null)
                old.forget(event.getPlayer().getUniqueId());

            final PlanetBorderListener next = BY_WORLD.get(event.getPlayer().getWorld().getUID());
            if (next != null)
                next.fakeBlocks.update(event.getPlayer(), event.getPlayer().getLocation());
        }

        @EventHandler
        public void onQuit(PlayerQuitEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getPlayer().getWorld().getUID());
            if (listener != null)
                listener.forget(event.getPlayer().getUniqueId());
        }

        @EventHandler
        public void onChunkLoad(PlayerChunkLoadEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getPlayer().getWorld().getUID());
            if (listener != null)
                listener.clientChunkChanged(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
        }

        @EventHandler
        public void onChunkUnload(PlayerChunkUnloadEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getPlayer().getWorld().getUID());
            if (listener != null)
                listener.clientChunkChanged(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
        }
    };

    private static final Consumer<BlockChangeEvent> BLOCK_CALLBACK = event -> {
        final PlanetBorderListener listener = BY_WORLD.get(event.getBlock().getWorld().getUID());
        if (listener != null)
            listener.onBlockChange(event);
    };

    private final @NotNull PlanetInstance planetInstance;
    private final PlanetBorderFakeBlocks fakeBlocks;

    public PlanetBorderListener(@NotNull PlanetInstance planetInstance) {
        this.planetInstance = planetInstance;
        this.fakeBlocks = new PlanetBorderFakeBlocks(planetInstance);
    }
    private final Map<UUID, Location> lastSafe = new HashMap<>();
    private @Nullable TaskContext resendTask;
    private volatile boolean requested;
    private boolean registered;

    private void handleMove(@NotNull PlayerMoveEvent event) {
        final Location from = event.getFrom();
        final Location to = event.getTo();
        final PlanetBorderOutline outline = planetInstance.getBorder().getOutline();

        if (outline.contains(to.getX(), to.getZ(), PLAYER_RADIUS)) {
            // Last valid position is kept for unusual cases where an escape
            // point at the current falling height would intersect a real block.
            lastSafe.put(event.getPlayer().getUniqueId(), to.clone());
        } else if (tooFarOutside(to.getX(), to.getZ())) {
            final Location safe = recover(to, lastSafe.get(event.getPlayer().getUniqueId()));
            event.setTo(safe);
            lastSafe.put(event.getPlayer().getUniqueId(), safe.clone());
        }

        // The client handles ordinary collisions; do not touch Y or velocity.
        fakeBlocks.update(event.getPlayer(), event.getTo());
    }

    /**
     * Horizontal distance to the closest owned unit square. This is at most
     * 49 bitset lookups and does not scan the outline on normal movement.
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
        final PlanetBorderOutline.Point point = planetInstance.getBorder().getOutline()
                .recover(attempted.getX(), attempted.getZ(), PLAYER_RADIUS);
        final Location safe = attempted.clone();
        safe.setX(point.x());
        safe.setZ(point.z());

        // Falling should continue at the same height unless doing so would
        // embed the player inside a real block.
        final var world = safe.getWorld();
        if ((!world.getBlockAt(safe).isPassable()
                || !world.getBlockAt(safe.clone().add(0, 1, 0)).isPassable())
                && previous != null
                && planetInstance.getBorder().getOutline()
                        .contains(previous.getX(), previous.getZ(), PLAYER_RADIUS)) {
            safe.setX(previous.getX());
            safe.setY(previous.getY());
            safe.setZ(previous.getZ());
        }
        return safe;
    }

    private void handleTeleport(@NotNull PlayerTeleportEvent event) {
        final Location to = event.getTo();
        final PlanetBorderOutline outline = planetInstance.getBorder().getOutline();
        if (!outline.contains(to.getX(), to.getZ(), PLAYER_RADIUS))
            event.setTo(recover(to, lastSafe.get(event.getPlayer().getUniqueId())));

        lastSafe.put(event.getPlayer().getUniqueId(), event.getTo().clone());

        // The chunk packet for a cross-world teleport must arrive before the
        // per-player fake block changes.
        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 1L, _ -> {
            if (registered && event.getPlayer().isOnline()
                    && event.getPlayer().getWorld() == planetInstance.getWorldInstance().getBukkitWorld())
                fakeBlocks.update(event.getPlayer(), event.getPlayer().getLocation());
        }));
    }

    private void clientChunkChanged(Player player, int chunkX, int chunkZ) {
        // A chunk packet can overwrite client-only block changes. One tick
        // later it is safe to retry after the chunk packet has been sent.
        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 1L, _ -> {
            if (registered && player.isOnline()
                    && player.getWorld() == planetInstance.getWorldInstance().getBukkitWorld())
                fakeBlocks.clientChunkChanged(player, chunkX, chunkZ);
        }));
    }

    private void forget(UUID playerId) {
        lastSafe.remove(playerId);
        fakeBlocks.forget(playerId);
    }

    public void refreshBorder() {
        if (registered) {
            lastSafe.clear();
            fakeBlocks.refreshAll();
        }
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
            this.resendTask = planetInstance.getPlanetScheduler().schedule(
                    "planet_fake_border_resend",
                    Tasks.timer(INSTANCE, 40L, 40L, _ -> fakeBlocks.resend())
            );
            for (final Player player : planetInstance.getWorldInstance().getBukkitWorld().getPlayers())
                fakeBlocks.update(player, player.getLocation());
        } else {
            BY_WORLD.remove(worldId, this);
            if (this.resendTask != null) {
                this.resendTask.cancel();
                this.resendTask = null;
            }
            fakeBlocks.clearAll();
            lastSafe.clear();
            if (BY_WORLD.isEmpty()) {
                HandlerList.unregisterAll(MOVE_LISTENER);
                BlockTrackerAPI.unregisterBlockChangeCallback(BLOCK_CALLBACK);
            }
        }

        this.registered = this.requested;
    }
}
