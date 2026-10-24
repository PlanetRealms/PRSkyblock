package com.planetrealms.skyblock.planet.remote.event;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
public class RemotePlanetCreateResponseEvent extends RemotePlanetEvent {
    private final @Nullable RemotePlanetData planetData;

    public RemotePlanetCreateResponseEvent(@NotNull UUID planetId,
                                            @Nullable RemotePlanetData planetData) {
        super(planetId);
        this.planetData = planetData;
    }
}