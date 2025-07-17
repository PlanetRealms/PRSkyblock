package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

public class RemotePlanetShutdownEvent extends RemotePlanetEvent {
    public RemotePlanetShutdownEvent(@NotNull RemotePlanetData planetData) {
        super(planetData);
    }
}
