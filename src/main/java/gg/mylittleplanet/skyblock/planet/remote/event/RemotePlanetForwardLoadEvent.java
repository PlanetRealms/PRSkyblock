package gg.mylittleplanet.skyblock.planet.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class RemotePlanetForwardLoadEvent extends RemotePlanetEvent {
    public RemotePlanetForwardLoadEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
