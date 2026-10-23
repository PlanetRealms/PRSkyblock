package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.border.PlanetBorderOutline;
import com.planetrealms.skyblock.planet.border.PlanetFakeBorder;
import com.planetrealms.toolkit.task.Tasks;
import dev.krakenied.blocktracker.BlockTrackerAPI;
import dev.krakenied.blocktracker.event.BlockChangeEvent;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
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
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Fake blocks provide vanilla client-side collisions. Server movement handling
 * only recovers players who get substantially outside (missing packets, cheats,
 * or a fast movement edge case). No normal wall-clamping or velocity packets.
 */
@RequiredArgsConstructor
public final class PlanetBorderListener {
    private static final double PLAYER_RADIUS = 0.30;
    private static final double ESCAPE_DISTANCE = 2.0;
    private static final double ESCAPE_DISTANCE_SQUARED = ESCAPE_DISTANCE * ESCAPE_DISTANCE;
    private static final Map<UUID, PlanetBorderListener> BY_WORLD = new ConcurrentHashMap<>();
    private static @Nullable BukkitTask maintenanceTask;

    private static final Listener EVENTS = new Listener() {
        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
        public void onMove(@NotNull PlayerMoveEvent event) {
            if (event instanceof PlayerTeleportEvent) return;
            final PlanetBorderListener listener = BY_WORLD.get(event.getPlayer().getWorld().getUID());
            if (listener != null)
                listener.handleMove(event);
        }

        @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
        public void onTeleport(@NotNull PlayerTeleportEvent event) {
            final Location to = event.getTo();
            if (to.getWorld() == null) return;
            final PlanetBorderListener listener = BY_WORLD.get(to.getWorld().getUID());
            if (listener != null)
                listener.handleTeleport(event);
        }

        @EventHandler
        public void onChunkLoad(@NotNull PlayerChunkLoadEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getWorld().getUID());
            if (listener != null)
                listener.onChunkLoad(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
        }

        @EventHandler
        public void onChunkUnload(@NotNull PlayerChunkUnloadEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getWorld().getUID());
            if (listener != null)
                listener.onChunkUnload(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
        }

        @EventHandler
        public void onChangedWorld(@NotNull PlayerChangedWorldEvent event) {
            final PlanetBorderListener old = BY_WORLD.get(event.getFrom().getUID());
            if (old != null) {
                old.fakeBorder().remove(event.getPlayer(), false);
                old.lastSafe.remove(event.getPlayer().getUniqueId());
            }
            refreshLater(event.getPlayer(), true);
        }

        @EventHandler
        public void onRespawn(@NotNull PlayerRespawnEvent event) {
            refreshLater(event.getPlayer(), true);
        }

        @EventHandler
        public void onJoin(@NotNull PlayerJoinEvent event) {
            refreshLater(event.getPlayer(), true);
        }

        @EventHandler
        public void onQuit(@NotNull PlayerQuitEvent event) {
            final PlanetBorderListener listener = BY_WORLD.get(event.getPlayer().getWorld().getUID());
            if (listener != null) {
                listener.fakeBorder().remove(event.getPlayer(), false);
                listener.lastSafe.remove(event.getPlayer().getUniqueId());
            }
        }
    };

    private static final Consumer<BlockChangeEvent> BLOCK_CALLBACK = event -> {
        final PlanetBorderListener listener = BY_WORLD.get(event.getBlock().getWorld().getUID());
        if (listener != null)
            listener.onBlockChange(event);
    };

    private final @NotNull PlanetInstance planetInstance;
    private final Map<UUID, Location> lastSafe = new HashMap<>();
    private @Nullable PlanetFakeBorder blocks;
    private volatile boolean requested;
    private boolean registered;

    private @NotNull PlanetFakeBorder fakeBorder() {
        if (blocks == null)
            blocks = new PlanetFakeBorder(planetInstance.getWorldInstance().getBukkitWorld(), planetInstance.getBorder());
        return blocks;
    }

    private void handleMove(@NotNull PlayerMoveEvent event) {
        final Location to = event.getTo();
        if (to == null) return;
        final Player player = event.getPlayer();
        fakeBorder().refresh(player, to, false);

        final PlanetBorder border = planetInstance.getBorder();
        final PlanetBorderOutline outline = border.getOutline();
        if (outline.contains(to.getX(), to.getZ(), PLAYER_RADIUS)) {
            lastSafe.put(player.getUniqueId(), to.clone());
            return;
        }

        // Walking against a barrier is never corrected. Only escaped players
        // farther than two blocks from any owned column are teleported back.
        if (withinTolerance(border, to.getX(), to.getZ()))
            return;

        final Location last = lastSafe.get(player.getUniqueId());
        final PlanetBorderOutline.Point safe = last != null
                && outline.contains(last.getX(), last.getZ(), PLAYER_RADIUS)
                ? new PlanetBorderOutline.Point(last.getX(), last.getZ())
                : outline.recover(to.getX(), to.getZ(), PLAYER_RADIUS);

        final Location recovered = to.clone();
        recovered.setX(safe.x());
        recovered.setZ(safe.z());
        event.setTo(recovered);
        lastSafe.put(player.getUniqueId(), recovered.clone());
        fakeBorder().refresh(player, recovered, true);
    }

    private static boolean withinTolerance(PlanetBorder border, double x, double z) {
        if (border.contains(x, z)) return true;
        final int cx = (int) Math.floor(x), cz = (int) Math.floor(z);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                final int bx = cx + dx, bz = cz + dz;
                if (!border.contains(bx, bz)) continue;

                // Distance from player center to the nearest point on this
                // unlocked block's square, not distance to its center.
                final double awayX = Math.max(0, Math.max(bx - x, x - (bx + 1)));
                final double awayZ = Math.max(0, Math.max(bz - z, z - (bz + 1)));
                if (awayX * awayX + awayZ * awayZ <= ESCAPE_DISTANCE_SQUARED)
                    return true;
            }
        }
        return false;
    }

    private void handleTeleport(@NotNull PlayerTeleportEvent event) {
        final Location to = event.getTo();
        final PlanetBorderOutline outline = planetInstance.getBorder().getOutline();
        if (!outline.contains(to.getX(), to.getZ(), PLAYER_RADIUS)) {
            final PlanetBorderOutline.Point safe = outline.recover(to.getX(), to.getZ(), PLAYER_RADIUS);
            final Location corrected = to.clone();
            corrected.setX(safe.x());
            corrected.setZ(safe.z());
            event.setTo(corrected);
        }
        lastSafe.remove(event.getPlayer().getUniqueId());
        refreshLater(event.getPlayer(), true);
    }

    private void onChunkLoad(Player player, int chunkX, int chunkZ) {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(INSTANCE, () -> onChunkLoad(player, chunkX, chunkZ));
            return;
        }
        fakeBorder().forgetChunk(player, chunkX, chunkZ);
        refreshLater(player, false);
    }

    private void onChunkUnload(Player player, int chunkX, int chunkZ) {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(INSTANCE, () -> onChunkUnload(player, chunkX, chunkZ));
            return;
        }
        fakeBorder().forgetChunk(player, chunkX, chunkZ);
    }

    private static void refreshLater(Player player, boolean force) {
        Bukkit.getScheduler().runTaskLater(INSTANCE, () -> {
            if (!player.isOnline()) return;
            final PlanetBorderListener listener = BY_WORLD.get(player.getWorld().getUID());
            if (listener != null)
                listener.fakeBorder().refresh(player, player.getLocation(), force);
        }, 2L);
    }

    public void refreshBorder() {
        if (!registered) return;
        fakeBorder().updateBorder(planetInstance.getBorder());
        lastSafe.clear();
    }

    private void onBlockChange(@NotNull BlockChangeEvent event) {
        if (!event.isCancellationSupported()) return;

        final Block block = event.getBlock();
        switch (event.getChangeType()) {
            case CREATED, REMOVED -> {
                if (!planetInstance.contains(block))
                    event.setCancelled(true);
            }
            case MOVED -> {
                final Block destination = event.getDestinationBlock();
                if (!planetInstance.contains(block) || destination == null
                        || !planetInstance.contains(destination))
                    event.setCancelled(true);
            }
        }
    }

    public void register() {
        this.requested = true;
        updateRegistration();
    }

    public void unregister() {
        this.requested = false;
        updateRegistration();
    }

    private void updateRegistration() {
        if (!Bukkit.isPrimaryThread()) {
            planetInstance.getPlanetScheduler().schedule(
                    "planet_border_update_registration", Tasks.sync(INSTANCE, _ -> updateRegistration()));
            return;
        }
        if (requested == registered) return;

        final UUID worldId = planetInstance.getWorldInstance().getBukkitWorld().getUID();
        if (requested) {
            if (BY_WORLD.isEmpty()) {
                Bukkit.getPluginManager().registerEvents(EVENTS, INSTANCE);
                BlockTrackerAPI.registerBlockChangeCallback(BLOCK_CALLBACK);
                maintenanceTask = Bukkit.getScheduler().runTaskTimer(INSTANCE, () -> {
                    for (final PlanetBorderListener listener : BY_WORLD.values()) {
                        for (final Player player : listener.planetInstance.getWorldInstance().getBukkitWorld().getPlayers())
                            listener.fakeBorder().refresh(player, player.getLocation(), false);
                    }
                }, 20L, 20L);
            }
            BY_WORLD.put(worldId, this);
            for (final Player player : planetInstance.getWorldInstance().getBukkitWorld().getPlayers())
                fakeBorder().refresh(player, player.getLocation(), true);
        } else {
            BY_WORLD.remove(worldId, this);
            if (blocks != null) {
                blocks.stop();
                blocks = null;
            }
            lastSafe.clear();
            if (BY_WORLD.isEmpty()) {
                HandlerList.unregisterAll(EVENTS);
                BlockTrackerAPI.unregisterBlockChangeCallback(BLOCK_CALLBACK);
                if (maintenanceTask != null) {
                    maintenanceTask.cancel();
                    maintenanceTask = null;
                }
            }
        }
        registered = requested;
    }
}
