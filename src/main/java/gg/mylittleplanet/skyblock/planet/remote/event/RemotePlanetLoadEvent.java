package gg.mylittleplanet.skyblock.planet.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class RemotePlanetLoadEvent extends RemotePlanetEvent {
    public RemotePlanetLoadEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
