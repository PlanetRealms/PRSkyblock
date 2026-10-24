package com.planetrealms.skyblock.planet.remote.event;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

public class ForwardPlanetLoadEvent extends ForwardPlanetRPCEvent<RemotePlanetData> {

    public ForwardPlanetLoadEvent(@NotNull UUID planetId) {
        super(planetId);
    }

    @Override
    public @NotNull Type getResponseType() {
        return RemotePlanetData.class;
    }
}
