package gg.mylittleplanet.skyblock.planet.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class ForwardPlanetLoadEvent extends RemotePlanetEvent {
    public ForwardPlanetLoadEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
