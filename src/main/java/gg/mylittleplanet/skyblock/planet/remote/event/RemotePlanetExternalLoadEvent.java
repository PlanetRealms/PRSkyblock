package gg.mylittleplanet.skyblock.planet.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class RemotePlanetExternalLoadEvent extends RemotePlanetEvent {
    public RemotePlanetExternalLoadEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
