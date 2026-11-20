package com.planetrealms.skyblock.planet.region.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Fires when a player leaves an unlocked planet region or disconnects there.
 * On a direct transition, the destination region has a separate entry event.
 *
 * @implSpec This event is called on the primary server thread.
 */
@Getter
@NotNullByDefault
public final class PlayerPlanetRegionLeaveEvent extends PlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    private final PlanetInstance planetInstance;
    private final PlanetRegionConfig region;
    private final boolean enteringAnotherRegion;

    public PlayerPlanetRegionLeaveEvent(
            Player player,
            PlanetInstance planetInstance,
            PlanetRegionConfig region,
            boolean enteringAnotherRegion
    ) {
        super(player);
        this.planetInstance = planetInstance;
        this.region = region;
        this.enteringAnotherRegion = enteringAnotherRegion;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
