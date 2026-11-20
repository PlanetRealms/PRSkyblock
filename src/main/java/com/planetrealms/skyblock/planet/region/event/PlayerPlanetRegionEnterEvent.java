package com.planetrealms.skyblock.planet.region.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Fires when a player enters an unlocked planet region. For movement and
 * teleports, the destination comes from the underlying event at monitor priority.
 *
 * @implSpec This event is called on the primary server thread.
 */
@NotNullByDefault
public final class PlayerPlanetRegionEnterEvent extends PlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    @Getter
    private final PlanetInstance planetInstance;
    @Getter
    private final PlanetRegionConfig region;
    private final Location destination;

    public PlayerPlanetRegionEnterEvent(
            Player player,
            PlanetInstance planetInstance,
            PlanetRegionConfig region,
            Location destination
    ) {
        super(player);
        this.planetInstance = planetInstance;
        this.region = region;
        this.destination = destination.clone();
    }

    public Location getDestination() {
        return this.destination.clone();
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
