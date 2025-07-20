package gg.mylittleplanet.skyblock.planet.remote.planet.event;

import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

public class RemotePlanetLoadEvent extends RemotePlanetEvent {
    public RemotePlanetLoadEvent(@NotNull RemotePlanetData planetData) {
        super(planetData);
    }
}
