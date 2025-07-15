package gg.mylittleplanet.skyblock.planet.event.remote;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class RemotePlanetLoadEvent extends RemotePlanetEvent {
    public RemotePlanetLoadEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
