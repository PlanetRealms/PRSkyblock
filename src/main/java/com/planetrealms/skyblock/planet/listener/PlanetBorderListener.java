
package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.border.PlanetBorder.BlockPosition;
import com.planetrealms.toolkit.entity.CancelMovePlayer;
import dev.krakenied.blocktracker.BlockTrackerAPI;
import dev.krakenied.blocktracker.event.BlockChangeEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Limits actions to within planet borders.
 */
@RequiredArgsConstructor
public class PlanetBorderListener implements Listener {
    private static final double BOUNCE_STRENGTH = 0.25;
    private static final double BOUNCE_CLEARANCE = 2.0;
    private static final double PLAYER_HALF_WIDTH = 0.32;

    private final @NotNull PlanetInstance planetInstance;
    private final Consumer<BlockChangeEvent> blockChangeCallback = this::onBlockChange;
    private final Predicate<Player> playerMovePredicate = this::onPlayerMove;

    private final Set<UUID> pendingBounces = new HashSet<>();
    private final Set<UUID> bouncingPlayers = new HashSet<>();

    private boolean onPlayerMove(final Player player) {
        final UUID playerId = player.getUniqueId();

        if (this.bouncingPlayers.contains(playerId))
            return false;

        if (!player.getWorld().equals(this.planetInstance.getWorldInstance().getBukkitWorld()))
            return false;

        if (!this.planetInstance.getPlanetData().getVisitors().contains(player)
                && !this.planetInstance.getOnlineMembers().contains(playerId))
            return false;

        final Location location = player.getLocation();
        final PlanetBorder border = this.planetInstance.getPlanetData().getPlanetBorder();

        if (border.contains(location))
            return false;

        if (this.pendingBounces.contains(playerId))
            return true;

        final BlockPosition target = border.getBounceTarget(
                location.getBlockX(),
                location.getBlockZ()
        );

        if (this.pendingBounces.add(playerId))
            Bukkit.getScheduler().runTask(INSTANCE, () -> this.bounceBack(player, target));

        return true;
    }

    private void bounceBack(final Player player, final BlockPosition target) {
        final UUID playerId = player.getUniqueId();
        this.pendingBounces.remove(playerId);

        if (!player.isOnline()
                || !player.getWorld().equals(this.planetInstance.getWorldInstance().getBukkitWorld()))
            return;

        final Location current = player.getLocation();
        final PlanetBorder border = this.planetInstance.getPlanetData().getPlanetBorder();

        if (border.contains(current) || !border.contains(target.x(), target.z()))
            return;

        final Location destination = current.clone();
        destination.setX(target.x() + 0.5);
        destination.setZ(target.z() + 0.5);

        final Vector direction = destination.toVector()
                .subtract(current.toVector())
                .setY(0);

        boolean applyPush = false;

        if (direction.lengthSquared() > 1.0E-6) {
            direction.normalize();

            // Only apply velocity if there is enough interior space.
            applyPush = this.hasBounceClearance(border, destination, direction);
        }

        this.bouncingPlayers.add(playerId);

        try {
            if (!player.teleport(destination))
                return;

            // Always clear horizontal momentum to prevent bounce loops.
            final Vector velocity = player.getVelocity();

            velocity.setX(applyPush ? direction.getX() * BOUNCE_STRENGTH : 0);
            velocity.setZ(applyPush ? direction.getZ() * BOUNCE_STRENGTH : 0);

            // Vertical velocity remains unchanged.
            player.setVelocity(velocity);
        } finally {
            this.bouncingPlayers.remove(playerId);
        }
    }

    /**
     * Checks whether a bounce has enough room to avoid immediately
     * hitting another border.
     *
     * <p>Samples the interior along the bounce direction, including
     * the player's horizontal footprint. This prevents repeated
     * bouncing in narrow corridors and tight corners.</p>
     *
     * <p>Only executed when a player actually hits a border.</p>
     */
    private boolean hasBounceClearance(
            @NotNull final PlanetBorder border,
            @NotNull final Location destination,
            @NotNull final Vector direction
    ) {
        for (double distance = 0; distance <= BOUNCE_CLEARANCE; distance += 0.25) {
            final double x = destination.getX() + direction.getX() * distance;
            final double z = destination.getZ() + direction.getZ() * distance;

            // Check all four corners of the player's horizontal hitbox.
            if (!border.contains(x - PLAYER_HALF_WIDTH, z - PLAYER_HALF_WIDTH)
                    || !border.contains(x - PLAYER_HALF_WIDTH, z + PLAYER_HALF_WIDTH)
                    || !border.contains(x + PLAYER_HALF_WIDTH, z - PLAYER_HALF_WIDTH)
                    || !border.contains(x + PLAYER_HALF_WIDTH, z + PLAYER_HALF_WIDTH))
                return false;
        }

        return true;
    }

    private void onBlockChange(final BlockChangeEvent event) {
        if (!event.isCancellationSupported())
            return;

        final Block block = event.getBlock();

        switch (event.getChangeType()) {
            case CREATED, REMOVED -> {
                if (this.blockNotWithinPlanet(block))
                    event.setCancelled(true);
            }

            case MOVED -> {
                final Block destinationBlock = event.getDestinationBlock();

                if (this.blockNotWithinPlanet(block)
                        || destinationBlock == null
                        || this.blockNotWithinPlanet(destinationBlock)) {
                    event.setCancelled(true);
                }
            }
        }
    }

    private boolean blockNotWithinPlanet(final Block block) {
        return !this.planetInstance.contains(block);
    }

    public void register() {
        BlockTrackerAPI.registerBlockChangeCallback(this.blockChangeCallback);
        CancelMovePlayer.registerPlayer(this.playerMovePredicate, true);
    }

    public void unregister() {
        BlockTrackerAPI.unregisterBlockChangeCallback(this.blockChangeCallback);
        CancelMovePlayer.unregisterPlayer(this.playerMovePredicate);

        this.pendingBounces.clear();
        this.bouncingPlayers.clear();
    }
}
