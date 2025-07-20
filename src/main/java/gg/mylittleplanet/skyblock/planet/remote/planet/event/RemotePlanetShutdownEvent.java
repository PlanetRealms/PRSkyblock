package gg.mylittleplanet.skyblock.planet.remote.planet.event;

import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

public class RemotePlanetShutdownEvent extends RemotePlanetEvent {
    public RemotePlanetShutdownEvent(@NotNull RemotePlanetData planetData) {
        super(planetData);
    }
}
