package gg.mylittleplanet.skyblock.planet.remote.event.player;

import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetRPCEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This is a base class for events that involve a player on a remote planet.
 */
@Getter
public abstract class RemotePlanetPlayerRPCEvent<T> extends RemotePlanetRPCEvent<T> {
    private final @NotNull UUID playerId;

    public RemotePlanetPlayerRPCEvent(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
