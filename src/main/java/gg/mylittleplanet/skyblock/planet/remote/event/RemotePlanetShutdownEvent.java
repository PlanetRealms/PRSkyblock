package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class RemotePlanetShutdownEvent extends RemotePlanetEvent {
    private final @NotNull RemotePlanetData planetData;

    public RemotePlanetShutdownEvent(@NotNull RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }
}
