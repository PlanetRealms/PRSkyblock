package com.planetrealms.skyblock.planet.border;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/**
 * A viewer-owned TextDisplay that is never spawned into the world.
 *
 * Like PacketItemDisplay, this uses Paper's detached Bukkit entity to produce
 * the correct native metadata values, then sends ProtocolLib packets. Relative
 * movement updates the existing client entity without re-spawning it.
 * All methods run on the primary thread.
 */
public final class PacketTextDisplay {
    private static final double POSITION_SCALE = 4096.0;
    private static final double MAX_RELATIVE_MOVE = 7.9;

    private final TextDisplay display;
    private final int entityId;
    private final PacketContainer spawnPacket;
    private Location location;

    public PacketTextDisplay(@NotNull Location location, @NotNull Component text, double insideX, double insideZ) {
        if (location.getWorld() == null)
            throw new IllegalArgumentException("PacketTextDisplay needs a world");

        this.location = location.clone();
        this.display = location.getWorld().createEntity(location, TextDisplay.class);
        display.setGravity(false);
        display.setInvulnerable(true);
        display.setBillboard(Display.Billboard.FIXED);
        display.setSeeThrough(true);
        display.setShadowRadius(0);
        display.setShadowStrength(0);
        display.setViewRange(1.6f);
        // Explicit culling dimensions are required for a detached display:
        // an empty/zero bounding volume can disappear at the edge of view.
        display.setDisplayWidth(4.0f);
        display.setDisplayHeight(3.0f);
        display.setTeleportDuration(5);

        // Keep the text facing the unlocked side of the wall. Its orientation
        // never changes with the viewer, unlike a CENTER billboard.
        final float rotation = (float) Math.atan2(insideX, insideZ);
        display.setTransformation(new Transformation(
                new Vector3f(), new Quaternionf().rotationY(rotation),
                new Vector3f(1, 1, 1), new Quaternionf()
        ));
        display.text(text);

        final var handle = ((CraftEntity) display).getHandle();
        this.entityId = handle.getId();
        final var manager = ProtocolLibrary.getProtocolManager();
        this.spawnPacket = manager.createPacket(PacketType.Play.Server.SPAWN_ENTITY);
        this.spawnPacket.getIntegers().write(0, entityId);
        this.spawnPacket.getUUIDs().write(0, handle.getUUID());
        this.spawnPacket.getEntityTypeModifier().write(0, display.getType());
        this.writeSpawnPosition(location);
    }

    private void writeSpawnPosition(@NotNull Location at) {
        spawnPacket.getDoubles()
                .write(0, at.getX())
                .write(1, at.getY())
                .write(2, at.getZ());
    }

    public boolean isInChunk(int x, int z) {
        return location.getBlockX() >> 4 == x && location.getBlockZ() >> 4 == z;
    }

    public @NotNull Location getLocation() {
        return location.clone();
    }

    public void show(@NotNull Player player) {
        final var manager = ProtocolLibrary.getProtocolManager();
        manager.sendServerPacket(player, spawnPacket);
        this.sendMetadata(player);
    }

    private void sendMetadata(@NotNull Player player) {
        final var values = ((CraftEntity) display).getHandle().getEntityData().getNonDefaultValues();
        if (values == null || values.isEmpty())
            throw new IllegalStateException("TextDisplay has no metadata");

        final var packet = ProtocolLibrary.getProtocolManager()
                .createPacket(PacketType.Play.Server.ENTITY_METADATA);
        packet.getIntegers().write(0, entityId);
        packet.getDataValueCollectionModifier().write(0,
                values.stream().map(WrappedDataValue::new).toList());
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);
    }

    public void updateText(@NotNull Player player, @NotNull Component text) {
        if (display.text().equals(text)) return;
        display.text(text);
        this.sendMetadata(player);
    }

    public void move(@NotNull Player player, @NotNull Location next) {
        final double dx = next.getX() - location.getX();
        final double dy = next.getY() - location.getY();
        final double dz = next.getZ() - location.getZ();
        if (dx == 0 && dy == 0 && dz == 0) return;

        final var manager = ProtocolLibrary.getProtocolManager();
        if (Math.max(Math.max(Math.abs(dx), Math.abs(dy)), Math.abs(dz)) >= MAX_RELATIVE_MOVE) {
            // Large flight/teleport movements cannot fit in a relative packet.
            // Re-create this viewer's client entity in place, keeping its ID.
            this.hide(player);
            this.location = next.clone();
            this.writeSpawnPosition(next);
            this.show(player);
            return;
        }

        final short sx = (short) Math.round(dx * POSITION_SCALE);
        final short sy = (short) Math.round(dy * POSITION_SCALE);
        final short sz = (short) Math.round(dz * POSITION_SCALE);
        if (sx == 0 && sy == 0 && sz == 0) return;

        final var packet = manager.createPacket(PacketType.Play.Server.REL_ENTITY_MOVE);
        packet.getIntegers().write(0, entityId);
        packet.getShorts().write(0, sx).write(1, sy).write(2, sz);
        packet.getBooleans().write(0, false);
        manager.sendServerPacket(player, packet);
        this.location.add(sx / POSITION_SCALE, sy / POSITION_SCALE, sz / POSITION_SCALE);
    }

    public void hide(@NotNull Player player) {
        final var packet = ProtocolLibrary.getProtocolManager()
                .createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        packet.getIntLists().write(0, List.of(entityId));
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);
    }
}
