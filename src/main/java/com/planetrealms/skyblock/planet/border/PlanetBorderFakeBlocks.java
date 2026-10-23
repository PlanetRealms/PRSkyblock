package com.planetrealms.skyblock.planet.border;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import org.bukkit.Chunk;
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

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Per-player, client-side collision along the exact cell boundary (not the
 * simplified visual outline). Never changes blocks in the actual world.
 *
 * Only air blocks in nearby exposed columns are spoofed. This preserves
 * real terrain, fluids and other client-visible block states. Swimmers in
 * water rely on the server-side escape recovery instead of a solid fake wall.
 * PlayerChunkLoadEvent invalidates the cache so new chunk data cannot erase
 * the fake barrier without it being restored.
 */
public final class PlanetBorderFakeBlocks {
    private static final int HORIZONTAL_RADIUS = 6;
    private static final int VERTICAL_SLICE = 8;
    private static final int BELOW = 24;
    private static final int ABOVE = 23;
    private static final BlockData BARRIER = Material.BARRIER.createBlockData();

    private final PlanetInstance planet;
    private final Map<UUID, Viewer> viewers = new HashMap<>();

    public PlanetBorderFakeBlocks(@NotNull PlanetInstance planet) {
        this.planet = planet;
    }

    public void update(@NotNull Player player, @NotNull Location position) {
        final World world = this.planet.getWorldInstance().getBukkitWorld();
        if (player.getWorld() != world || position.getWorld() != world) return;

        final Viewer viewer = this.viewers.computeIfAbsent(player.getUniqueId(), _ -> new Viewer());
        final int x = position.getBlockX();
        final int z = position.getBlockZ();
        final int band = Math.floorDiv(position.getBlockY(), VERTICAL_SLICE);

        final PlanetBorder border = this.planet.getBorder();
        final Set<Position> wanted = new HashSet<>();
        final int bottom = Math.max(world.getMinHeight(), band * VERTICAL_SLICE - BELOW);
        final int top = Math.min(world.getMaxHeight() - 1, band * VERTICAL_SLICE + ABOVE);
        final boolean outside = !border.getOutline().contains(position.getX(), position.getZ(), 0.30);
        if (viewer.x == x && viewer.z == z && viewer.band == band && viewer.outside == outside)
            return;

        for (int bx = x - HORIZONTAL_RADIUS; bx <= x + HORIZONTAL_RADIUS; bx++) {
            for (int bz = z - HORIZONTAL_RADIUS; bz <= z + HORIZONTAL_RADIUS; bz++) {
                if (border.contains(bx, bz) || !exposed(border, bx, bz)) continue;
                if (!sent(player, world, bx, bz)) continue;

                for (int by = bottom; by <= top; by++) {
                    // If a chunk update was missed and the player has already
                    // crossed the wall, do not create barriers inside their body.
                    if (outside && by >= position.getBlockY()
                            && by <= position.getBlockY() + 1
                            && Math.abs(bx + 0.5 - position.getX()) < 0.8
                            && Math.abs(bz + 0.5 - position.getZ()) < 0.8)
                        continue;

                    // Never replace real terrain, water or other non-air blocks
                    // with a client-side barrier. Existing solid blocks already
                    // have vanilla collision; fluids must remain visible.
                    if (world.getBlockAt(bx, by, bz).getType().isAir())
                        wanted.add(new Position(bx, by, bz));
                }
            }
        }

        final Map<Location, BlockData> changes = new HashMap<>();
        for (final Position old : viewer.blocks) {
            if (!wanted.contains(old) && sent(player, world, old.x, old.z))
                changes.put(old.location(world), world.getBlockAt(old.x, old.y, old.z).getBlockData());
        }
        for (final Position added : wanted) {
            if (!viewer.blocks.contains(added))
                changes.put(added.location(world), BARRIER);
        }

        if (!changes.isEmpty()) {
            try {
                player.sendMultiBlockChange(changes);
            } catch (RuntimeException ex) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE,
                        "Could not synchronize fake planet border for " + player.getUniqueId(), ex);
                return;
            }
        }

        viewer.blocks.clear();
        viewer.blocks.addAll(wanted);
        viewer.x = x;
        viewer.z = z;
        viewer.band = band;
        viewer.outside = outside;
    }

    private static boolean exposed(PlanetBorder border, int x, int z) {
        return border.contains(x + 1, z) || border.contains(x - 1, z)
                || border.contains(x, z + 1) || border.contains(x, z - 1);
    }

    private static boolean sent(Player player, World world, int x, int z) {
        final int chunkX = x >> 4, chunkZ = z >> 4;
        return world.isChunkLoaded(chunkX, chunkZ)
                && player.isChunkSent(Chunk.getChunkKey(chunkX, chunkZ));
    }

    public void clientChunkChanged(@NotNull Player player, int chunkX, int chunkZ) {
        final Viewer viewer = this.viewers.get(player.getUniqueId());
        if (viewer == null) return;
        viewer.blocks.removeIf(block -> (block.x >> 4) == chunkX && (block.z >> 4) == chunkZ);
        viewer.invalidate();
        this.update(player, player.getLocation());
    }

    public void refreshAll() {
        for (final UUID id : Set.copyOf(this.viewers.keySet())) {
            final Player player = org.bukkit.Bukkit.getPlayer(id);
            if (player == null || player.getWorld() != this.planet.getWorldInstance().getBukkitWorld()) {
                this.viewers.remove(id);
                continue;
            }
            this.viewers.get(id).invalidate();
            this.update(player, player.getLocation());
        }
    }

    /**
     * Periodically reassert fake blocks if another plugin has replaced their
     * client-side block state. The set is bounded to the area near each player.
     */
    public void resend() {
        final World world = this.planet.getWorldInstance().getBukkitWorld();
        for (final var entry : this.viewers.entrySet()) {
            final Player player = org.bukkit.Bukkit.getPlayer(entry.getKey());
            if (player == null || player.getWorld() != world) continue;

            // Real blocks may have changed while the player stood still (water
            // flow, growth, block placement). Rebuild the air-only wall first,
            // restoring any formerly fake locations now occupied by real blocks.
            final Viewer viewer = entry.getValue();
            viewer.invalidate();
            this.update(player, player.getLocation());
            if (viewer.x == Integer.MIN_VALUE) continue;

            final Map<Location, BlockData> changes = new HashMap<>();
            for (final Position pos : viewer.blocks) {
                if (sent(player, world, pos.x, pos.z))
                    changes.put(pos.location(world), BARRIER);
            }
            if (!changes.isEmpty()) {
                try {
                    player.sendMultiBlockChange(changes);
                } catch (RuntimeException ex) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE,
                            "Could not resend fake border blocks for " + player.getUniqueId(), ex);
                }
            }
        }
    }

    public void forget(@NotNull UUID playerId) {
        this.viewers.remove(playerId);
    }

    public void clearAll() {
        final World world = this.planet.getWorldInstance().getBukkitWorld();
        for (final var entry : this.viewers.entrySet()) {
            final Player player = org.bukkit.Bukkit.getPlayer(entry.getKey());
            if (player == null || player.getWorld() != world) continue;

            final Map<Location, BlockData> changes = new HashMap<>();
            for (final Position pos : entry.getValue().blocks) {
                if (sent(player, world, pos.x, pos.z))
                    changes.put(pos.location(world), world.getBlockAt(pos.x, pos.y, pos.z).getBlockData());
            }
            if (!changes.isEmpty()) {
                try {
                    player.sendMultiBlockChange(changes);
                } catch (RuntimeException ex) {
                    DEBUG_LOGGER.error(DebugSourceImpl.PLANET_INSTANCE,
                            "Could not restore fake border blocks for " + player.getUniqueId(), ex);
                }
            }
        }
        this.viewers.clear();
    }

    private static final class Viewer {
        private int x = Integer.MIN_VALUE;
        private int z = Integer.MIN_VALUE;
        private int band = Integer.MIN_VALUE;
        private boolean outside;
        private final Set<Position> blocks = new HashSet<>();

        private void invalidate() {
            x = Integer.MIN_VALUE;
        }
    }

    private record Position(int x, int y, int z) {
        private Location location(World world) {
            return new Location(world, x, y, z);
        }
    }
}
