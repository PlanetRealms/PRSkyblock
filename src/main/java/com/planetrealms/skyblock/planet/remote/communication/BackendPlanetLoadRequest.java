package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

public class BackendPlanetLoadRequest extends PlanetRPCRequest<RemotePlanetData> {

    public BackendPlanetLoadRequest(@NotNull UUID planetId) {
        super(planetId);
    }

    @Override
    public @NotNull Type getResponseType() {
        return RemotePlanetData.class;
    }
}
