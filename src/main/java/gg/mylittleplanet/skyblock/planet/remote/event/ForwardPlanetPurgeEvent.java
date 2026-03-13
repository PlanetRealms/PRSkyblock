package gg.mylittleplanet.skyblock.planet.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class ForwardPlanetPurgeEvent extends RemotePlanetEvent {
    public ForwardPlanetPurgeEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
