package gg.mylittleplanet.skyblock.planet.remote.event.player;

import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class RemotePlanetPlayerEvent extends RemotePlanetEvent {
    private final @NotNull UUID playerId;

    public RemotePlanetPlayerEvent(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
