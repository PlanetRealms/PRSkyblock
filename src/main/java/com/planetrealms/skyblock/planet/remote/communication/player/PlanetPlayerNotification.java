package com.planetrealms.skyblock.planet.remote.communication.player;

import com.planetrealms.skyblock.planet.remote.communication.PlanetNotification;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This is a base class for events that involve a player on a remote planet.
 */
@Getter
public abstract class PlanetPlayerNotification extends PlanetNotification {
    private final @NotNull UUID playerId;

    public PlanetPlayerNotification(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
