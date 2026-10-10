package com.planetrealms.skyblock.planet.border;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Renders one scaled ItemDisplay per configured X/Z border column.
 *
 * <p>Only loaded chunks receive entities. Chunk load/unload events maintain
 * the rendered portion without forcing unvisited world chunks to load.
 * All spawned displays are non-persistent and are removed on level changes
 * and planet shutdown. This is visual only; PlanetBorder owns collision checks.</p>
 */
public final class PlanetBorderDisplayRenderer {
    private final @NotNull World world;
    private final @NotNull PlanetBorderItemDisplay configuration;
    private final @NotNull ItemStack item;
    private final @NotNull Map<Long, List<PlanetBorder.BlockPosition>> blocksByChunk = new HashMap<>();
    private final @NotNull Map<Long, List<ItemDisplay>> displaysByChunk = new HashMap<>();

    public PlanetBorderDisplayRenderer(@NotNull World world, @NotNull PlanetBorder border) {
        this.world = world;
        this.configuration = Objects.requireNonNull(border.getItemDisplay(), "Missing planet border item display");

        if (this.configuration.height() <= 0)
            throw new IllegalArgumentException("Planet border item display height must be positive");
        if (this.configuration.y() < world.getMinHeight() || this.configuration.y() >= world.getMaxHeight())
            throw new IllegalArgumentException("Planet border item display Y is outside the world height");

        this.item = Objects.requireNonNull(this.configuration.item(), "Missing planet border item")
                .build();

        for (final PlanetBorder.BlockPosition block : border.getBlocks()) {
            final long key = chunkKey(block.x() >> 4, block.z() >> 4);
            this.blocksByChunk.computeIfAbsent(key, _ -> new ArrayList<>()).add(block);
        }
    }

    /**
     * Initializes displays for chunks which are already loaded when a planet
     * instance is created or upgraded. Does not load any new chunks.
     */
    public void spawnLoadedChunks() {
        for (final long key : this.blocksByChunk.keySet()) {
            final int chunkX = (int) (key >> 32);
            final int chunkZ = (int) key;

            if (this.world.isChunkLoaded(chunkX, chunkZ))
                this.spawnChunk(chunkX, chunkZ);
        }
    }

    /**
     * Spawns each column exactly once per loaded chunk.
     */
    public void spawnChunk(int chunkX, int chunkZ) {
        final long key = chunkKey(chunkX, chunkZ);
        final List<PlanetBorder.BlockPosition> columns = this.blocksByChunk.get(key);
        if (columns == null || this.displaysByChunk.containsKey(key))
            return;

        final List<ItemDisplay> spawned = new ArrayList<>(columns.size());
        this.displaysByChunk.put(key, spawned);

        try {
            for (final PlanetBorder.BlockPosition block : columns)
                spawned.add(this.spawnDisplay(block));
        } catch (RuntimeException e) {
            this.removeChunk(chunkX, chunkZ);
            throw e;
        }
    }

    /**
     * Removes only this chunk's display entities when it unloads.
     */
    public void removeChunk(int chunkX, int chunkZ) {
        final List<ItemDisplay> displays = this.displaysByChunk.remove(chunkKey(chunkX, chunkZ));
        if (displays == null)
            return;

        for (final ItemDisplay display : displays)
            display.remove();
    }

    /**
     * Removes all entities previously created for this planet border.
     */
    public void removeAll() {
        for (final List<ItemDisplay> displays : this.displaysByChunk.values()) {
            for (final ItemDisplay display : displays)
                display.remove();
        }

        this.displaysByChunk.clear();
    }

    private @NotNull ItemDisplay spawnDisplay(@NotNull PlanetBorder.BlockPosition block) {
        // The configured Y is the actual entity anchor. The custom item model's
        // origin controls whether the stretched geometry extends above/below Y.
        final Location location = new Location(
                this.world,
                block.x() + 0.5,
                this.configuration.y(),
                block.z() + 0.5
        );

        return this.world.spawn(location, ItemDisplay.class, display -> {
            display.setPersistent(false);
            display.setGravity(false);
            display.setInvulnerable(true);
            display.setSilent(true);

            display.setItemStack(this.item.clone());
            display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.NONE);
            display.setBillboard(Display.Billboard.FIXED);
            display.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new Quaternionf(),
                    new Vector3f(1f, this.configuration.height(), 1f),
                    new Quaternionf()
            ));

            // Use the transformed height for client-side culling.
            display.setDisplayWidth(2f);
            display.setDisplayHeight(this.configuration.height());
            display.setViewRange(4f);
            display.setShadowRadius(0f);
            display.setShadowStrength(0f);
        });
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xffffffffL);
    }
}
