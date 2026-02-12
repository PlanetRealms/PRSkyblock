package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
public class ForwardPlanetCreateResponseEvent extends RemotePlanetEvent {
    private final @Nullable RemotePlanetData planetData;

    public ForwardPlanetCreateResponseEvent(@NotNull UUID planetId,
                                            @Nullable RemotePlanetData planetData) {
        super(planetId);
        this.planetData = planetData;
    }
}