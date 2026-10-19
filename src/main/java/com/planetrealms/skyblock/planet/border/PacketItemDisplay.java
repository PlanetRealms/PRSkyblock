package com.planetrealms.skyblock.planet.border;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/** Client-only ItemDisplay, with one stable ID and cached packets per visual panel. */
public final class PacketItemDisplay {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1_500_000_000);
    private final int entityId = NEXT_ID.getAndIncrement();
    private final PacketContainer spawn;
    private final PacketContainer metadata;

    public PacketItemDisplay(@NotNull Location location, @NotNull ItemStack item,
                             @NotNull Vector3f translation, @NotNull Quaternionf rotation,
                             @NotNull Vector3f scale, float width, float height) {
        spawn = ProtocolLibrary.getProtocolManager().createPacket(PacketType.Play.Server.SPAWN_ENTITY);
        spawn.getIntegers().write(0, entityId);
        spawn.getUUIDs().write(0, UUID.randomUUID());
        spawn.getEntityTypeModifier().write(0, EntityType.ITEM_DISPLAY);
        spawn.getDoubles().write(0, location.getX()).write(1, location.getY()).write(2, location.getZ());

        // Minecraft 1.21.x Display / ItemDisplay metadata indexes.
        final WrappedDataWatcher watcher = new WrappedDataWatcher();
        final var vectorSerializer = getSerializer(Vector3f.class, Vector3fc.class);
        final var quaternionSerializer = getSerializer(Quaternionf.class, Quaternionfc.class);
        watcher.setObject(11, vectorSerializer, new Vector3f(translation));
        watcher.setObject(12, vectorSerializer, new Vector3f(scale));
        watcher.setObject(13, quaternionSerializer, new Quaternionf(rotation));
        watcher.setObject(14, quaternionSerializer, new Quaternionf());
        watcher.setObject(15, WrappedDataWatcher.Registry.get(Byte.class), (byte) 0); // fixed billboard
        watcher.setObject(17, WrappedDataWatcher.Registry.get(Float.class), 1.6f);
        watcher.setObject(18, WrappedDataWatcher.Registry.get(Float.class), 0f);
        watcher.setObject(19, WrappedDataWatcher.Registry.get(Float.class), 0f);
        watcher.setObject(20, WrappedDataWatcher.Registry.get(Float.class), width);
        watcher.setObject(21, WrappedDataWatcher.Registry.get(Float.class), height);
        watcher.setItemStack(23, item.clone(), false);
        watcher.setObject(24, WrappedDataWatcher.Registry.get(Byte.class), (byte) 8); // FIXED item

        metadata = ProtocolLibrary.getProtocolManager().createPacket(PacketType.Play.Server.ENTITY_METADATA);
        metadata.getIntegers().write(0, entityId);
        metadata.getDataValueCollectionModifier().write(0, watcher.toDataValueCollection());
    }

    /**
     * Newer Minecraft versions declare their metadata serializers against
     * JOML interfaces rather than concrete Vector3f/Quaternionf classes.
     */
    private static WrappedDataWatcher.Serializer getSerializer(
            @NotNull Class<?> concrete, @NotNull Class<?> interfaceType) {
        var serializer = WrappedDataWatcher.Registry.get(concrete);
        if (serializer == null)
            serializer = WrappedDataWatcher.Registry.get(interfaceType);
        if (serializer == null)
            throw new IllegalStateException("ProtocolLib has no metadata serializer for "
                    + concrete.getName() + " / " + interfaceType.getName());
        return serializer;
    }

    public void show(@NotNull Player player) {
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, spawn);
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, metadata);
    }

    public void hide(@NotNull Player player) {
        final PacketContainer destroy = ProtocolLibrary.getProtocolManager()
                .createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        destroy.getIntLists().write(0, List.of(entityId));
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, destroy);
    }
}
