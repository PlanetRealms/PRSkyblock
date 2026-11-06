package com.planetrealms.skyblock.planet.remote.communication.player;

import com.planetrealms.skyblock.planet.remote.communication.PlanetNotification;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

/**
 * This is a base class for events that involve a player on a remote planet.
 */
@Getter
@NotNullByDefault
public abstract class PlanetPlayerNotification extends PlanetNotification {
    private final UUID playerId;

    public PlanetPlayerNotification(UUID planetId, UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
