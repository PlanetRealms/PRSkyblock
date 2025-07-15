package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

public class RemotePlanetLoadEvent extends RemotePlanetEvent {
    public RemotePlanetLoadEvent(@NotNull RemotePlanetData planetData) {
        super(planetData);
    }
}
