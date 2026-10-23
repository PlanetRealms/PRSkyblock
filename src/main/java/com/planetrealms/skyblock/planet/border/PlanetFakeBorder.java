package com.planetrealms.skyblock.planet.border;

import io.papermc.paper.math.Position;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A short, client-only wall along the exact unlocked-cell boundary.
 * Real blocks are never changed. A player only receives nearby wall cells
 * and a vertical window which follows them while jumping or falling.
 */
public final class PlanetFakeBorder {
    private static final int HORIZONTAL_RADIUS = 7;
    private static final int BELOW = 16;
    private static final int ABOVE = 12;
    private static final int VERTICAL_REFRESH = 4;
    private static final int RESEND_TICKS = 40;
    private static final BlockData BARRIER = Material.BARRIER.createBlockData();

    private final World world;
    private final Map<UUID, Viewer> viewers = new HashMap<>();
    private PlanetBorder border;

    public PlanetFakeBorder(@NotNull World world, @NotNull PlanetBorder border) {
        this.world = world;
        this.border = border;
    }

    public void updateBorder(@NotNull PlanetBorder border) {
        this.border = border;
        for (final UUID id : Set.copyOf(viewers.keySet())) {
            final Player player = Bukkit.getPlayer(id);
            if (player != null && player.isOnline() && player.getWorld().equals(world))
                refresh(player, player.getLocation(), true);
            else
                viewers.remove(id);
        }
    }

    public void refresh(@NotNull Player player, @NotNull Location location, boolean force) {
        if (!player.isOnline() || !world.equals(player.getWorld())) return;

        final int x = location.getBlockX();
        final int y = location.getBlockY();
        final int z = location.getBlockZ();
        final int tick = Bukkit.getCurrentTick();
        final Viewer viewer = viewers.computeIfAbsent(player.getUniqueId(), _ -> new Viewer());

        if (!force && viewer.x == x && viewer.z == z
                && Math.abs(viewer.y - y) < VERTICAL_REFRESH
                && tick - viewer.lastUpdate < RESEND_TICKS)
            return;

        final Set<Position> wanted = new HashSet<>();
        final int minY = Math.max(world.getMinHeight(), y - BELOW);
        final int maxY = Math.min(world.getMaxHeight() - 1, y + ABOVE);

        for (int bx = x - HORIZONTAL_RADIUS; bx <= x + HORIZONTAL_RADIUS; bx++) {
            for (int bz = z - HORIZONTAL_RADIUS; bz <= z + HORIZONTAL_RADIUS; bz++) {
                if (border.contains(bx, bz) || !isBoundaryCell(bx, bz)
                        || !world.isChunkLoaded(bx >> 4, bz >> 4))
                    continue;
                for (int by = minY; by <= maxY; by++)
                    wanted.add(Position.block(bx, by, bz));
            }
        }

        final Map<Position, BlockData> changes = new HashMap<>();
        for (final Position old : viewer.sent) {
            if (wanted.contains(old) || !world.isChunkLoaded(old.blockX() >> 4, old.blockZ() >> 4))
                continue;
            changes.put(old, world.getBlockAt(old.blockX(), old.blockY(), old.blockZ()).getBlockData());
        }
        for (final Position position : wanted) {
            if (force || !viewer.sent.contains(position)
                    || tick - viewer.lastUpdate >= RESEND_TICKS)
                changes.put(position, BARRIER);
        }

        if (!changes.isEmpty())
            player.sendMultiBlockChange(changes);

        viewer.sent.clear();
        viewer.sent.addAll(wanted);
        viewer.x = x;
        viewer.y = y;
        viewer.z = z;
        viewer.lastUpdate = tick;
    }

    // Also cover diagonal neighbors so there is no gap around a convex corner.
    private boolean isBoundaryCell(int x, int z) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if ((dx != 0 || dz != 0) && border.contains(x + dx, z + dz))
                    return true;
            }
        }
        return false;
    }

    /**
     * A chunk packet replaces the client's fake blocks. Forget those entries
     * and let the chunk-load handler reapply them after delivery.
     */
    public void forgetChunk(@NotNull Player player, int chunkX, int chunkZ) {
        final Viewer viewer = viewers.get(player.getUniqueId());
        if (viewer == null) return;
        viewer.sent.removeIf(position ->
                (position.blockX() >> 4) == chunkX && (position.blockZ() >> 4) == chunkZ);
        viewer.x = Integer.MIN_VALUE; // Recompute even if the player is standing still.
    }

    public void remove(@NotNull Player player, boolean restore) {
        final Viewer viewer = viewers.remove(player.getUniqueId());
        if (viewer == null || !restore || !player.isOnline() || !player.getWorld().equals(world))
            return;

        final Map<Position, BlockData> changes = new HashMap<>();
        for (final Position position : viewer.sent) {
            if (world.isChunkLoaded(position.blockX() >> 4, position.blockZ() >> 4))
                changes.put(position, world.getBlockAt(
                        position.blockX(), position.blockY(), position.blockZ()).getBlockData());
        }
        if (!changes.isEmpty())
            player.sendMultiBlockChange(changes);
    }

    public void stop() {
        for (final UUID id : Set.copyOf(viewers.keySet())) {
            final Player player = Bukkit.getPlayer(id);
            if (player != null)
                remove(player, true);
        }
        viewers.clear();
    }

    private static final class Viewer {
        private final Set<Position> sent = new HashSet<>();
        private int x = Integer.MIN_VALUE;
        private int y = Integer.MIN_VALUE;
        private int z = Integer.MIN_VALUE;
        private int lastUpdate = Integer.MIN_VALUE;
    }
}
