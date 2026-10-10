
package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.planet.PlanetInstance;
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

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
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
    private static final double BOUNCE_STRENGTH = 0.4;

    private final @NotNull PlanetInstance planetInstance;
    private final Consumer<BlockChangeEvent> blockChangeCallback = this::onBlockChange;
    private final Predicate<Player> playerMovePredicate = this::onPlayerMove;

    private final Map<UUID, Location> lastValidLocations = new HashMap<>();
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

        if (this.planetInstance.contains(location.toVector(), false)) {
            this.lastValidLocations.put(playerId, location);
            return false;
        }

        // Without a known safe position, don't trap the player.
        if (!this.lastValidLocations.containsKey(playerId))
            return false;

        if (this.pendingBounces.add(playerId))
            Bukkit.getScheduler().runTask(INSTANCE, () -> this.bounceBack(player));

        return true;
    }

    private void bounceBack(final Player player) {
        final UUID playerId = player.getUniqueId();
        this.pendingBounces.remove(playerId);

        if (!player.isOnline()
                || !player.getWorld().equals(this.planetInstance.getWorldInstance().getBukkitWorld()))
            return;

        final Location lastValid = this.lastValidLocations.get(playerId);

        if (lastValid == null
                || !this.planetInstance.contains(lastValid.toVector(), false))
            return;

        final Location current = player.getLocation();

        if (this.planetInstance.contains(current.toVector(), false))
            return;

        final Vector direction = lastValid.toVector()
                .subtract(current.toVector())
                .setY(0);

        final Location target = lastValid.clone();
        target.setYaw(current.getYaw());
        target.setPitch(current.getPitch());

        this.bouncingPlayers.add(playerId);

        try {
            if (player.teleport(target) && direction.lengthSquared() > 0)
                player.setVelocity(
                        direction.normalize().multiply(BOUNCE_STRENGTH)
                );
        } finally {
            this.bouncingPlayers.remove(playerId);
        }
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

        this.lastValidLocations.clear();
        this.pendingBounces.clear();
        this.bouncingPlayers.clear();
    }
}
