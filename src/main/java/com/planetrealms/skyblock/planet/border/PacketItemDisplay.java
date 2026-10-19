package com.planetrealms.skyblock.planet.border;

import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Pure client-side ItemDisplay. The Bukkit entity is created but NEVER added
 * to the world: Paper's createEntity() builds a detached vanilla entity.
 *
 * Use the server's native entity metadata serialization rather than hardcoding
 * metadata indexes. The native packets are built once and sent through the
 * player's NMS connection, without ProtocolLib in the rendering path.
 *
 * All methods must be called from the primary server thread.
 */
public final class PacketItemDisplay {
    private final int entityId;
    private final int originChunkX;
    private final int originChunkZ;
    private final ClientboundAddEntityPacket spawnPacket;
    private final ClientboundSetEntityDataPacket metadataPacket;

    public PacketItemDisplay(@NotNull Location location, @NotNull ItemStack item,
                             @NotNull Vector3f translation, @NotNull Quaternionf rotation,
                             @NotNull Vector3f scale, float width, float height) {
        if (location.getWorld() == null)
            throw new IllegalArgumentException("PacketItemDisplay location has no world");

        // createEntity does NOT spawn or register an entity in the world.
        // The regular Bukkit setters ensure every metadata field uses the
        // exact serializer, index, and item components of this server build.
        final ItemDisplay display = location.getWorld().createEntity(location, ItemDisplay.class);
        display.setGravity(false);
        display.setInvulnerable(true);
        display.setItemStack(item.clone());
        display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
        display.setBillboard(Display.Billboard.FIXED);
        display.setShadowRadius(0);
        display.setShadowStrength(0);
        display.setViewRange(1.6f);
        display.setTransformation(new Transformation(
                new Vector3f(translation),
                new Quaternionf(rotation),
                new Vector3f(scale),
                new Quaternionf()
        ));
        display.setDisplayWidth(width);
        display.setDisplayHeight(height);

        final var handle = ((CraftEntity) display).getHandle();
        this.entityId = handle.getId();
        this.originChunkX = location.getBlockX() >> 4;
        this.originChunkZ = location.getBlockZ() >> 4;

        this.spawnPacket = new ClientboundAddEntityPacket(
                entityId, handle.getUUID(), location.getX(), location.getY(), location.getZ(),
                location.getPitch(), location.getYaw(), handle.getType(), 0, Vec3.ZERO, location.getYaw()
        );
        final var trackedValues = handle.getEntityData().getNonDefaultValues();
        if (trackedValues == null || trackedValues.isEmpty())
            throw new IllegalStateException("ItemDisplay has no non-default metadata");
        this.metadataPacket = new ClientboundSetEntityDataPacket(entityId, trackedValues);
    }

    public boolean isInChunk(int chunkX, int chunkZ) {
        return originChunkX == chunkX && originChunkZ == chunkZ;
    }

    public void show(@NotNull Player player) {
        final var connection = ((CraftPlayer) player).getHandle().connection;
        connection.send(spawnPacket);
        connection.send(metadataPacket);
    }

    public void hide(@NotNull Player player) {
        ((CraftPlayer) player).getHandle().connection.send(
                new ClientboundRemoveEntitiesPacket(entityId)
        );
    }
}
