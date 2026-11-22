package com.planetrealms.skyblock.planet.region.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.player.PlanetPlayerEvent;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Fires when a player leaves an unlocked planet region or disconnects there.
 * On a direct transition, the destination region has a separate entry event.
 *
 * @implSpec This event is called on the primary server thread.
 */
@Getter
@NotNullByDefault
public final class PlanetPlayerRegionLeaveEvent extends PlanetPlayerEvent {
    private final PlanetRegionConfig region;
    private final boolean enteringAnotherRegion;

    public PlanetPlayerRegionLeaveEvent(
            PlanetInstance planetInstance,
            PRPlayer player,
            PlanetRegionConfig region,
            boolean enteringAnotherRegion
    ) {
        super(planetInstance, player);
        this.region = region;
        this.enteringAnotherRegion = enteringAnotherRegion;
    }
}
