package gg.mylittleplanet.skyblock.planet.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class PlanetForwardLoadEvent extends RemotePlanetEvent {
    public PlanetForwardLoadEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
