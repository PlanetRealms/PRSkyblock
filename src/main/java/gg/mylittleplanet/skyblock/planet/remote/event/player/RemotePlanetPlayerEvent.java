package gg.mylittleplanet.skyblock.planet.remote.event.player;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class RemotePlanetPlayerEvent extends RemotePlanetEvent {
    private final @NotNull UUID playerId;

    public RemotePlanetPlayerEvent(@NotNull RemotePlanetData planetData, @NotNull UUID playerId) {
        super(planetData);
        this.playerId = playerId;
    }
}
