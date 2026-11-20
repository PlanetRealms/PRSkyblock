package com.planetrealms.skyblock.planet.region.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.player.PlanetPlayerEvent;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Fires when a player enters an unlocked planet region. For movement and
 * teleports, the destination comes from the underlying event at monitor priority.
 *
 * @implSpec This event is called on the primary server thread.
 */
@NotNullByDefault
@Getter
public final class PlanetPlayerRegionEnterEvent extends PlanetPlayerEvent {
    private final PlanetRegionConfig region;
    private final Location destination;

    public PlanetPlayerRegionEnterEvent(
            PlanetInstance planetInstance,
            PRPlayer player,
            PlanetRegionConfig region,
            Location destination
    ) {
        super(planetInstance, player);
        this.region = region;
        this.destination = destination.clone();
    }
}
