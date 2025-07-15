package gg.mylittleplanet.skyblock.planet.event.remote;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class RemotePlanetShutdownEvent extends RemotePlanetEvent{
    public RemotePlanetShutdownEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
