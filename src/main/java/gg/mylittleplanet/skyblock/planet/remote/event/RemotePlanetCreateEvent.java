package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

public class RemotePlanetCreateEvent extends RemotePlanetEvent {
    public RemotePlanetCreateEvent(@NotNull RemotePlanetData planetData) {
        super(planetData);
    }
}
