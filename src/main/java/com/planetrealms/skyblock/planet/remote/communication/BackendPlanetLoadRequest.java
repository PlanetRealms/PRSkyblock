package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

@NotNullByDefault
public class BackendPlanetLoadRequest extends PlanetRequest<RemotePlanetData> {

    public BackendPlanetLoadRequest(UUID planetId) {
        super(planetId);
    }

    @Override
    public Type getResponseType() {
        return RemotePlanetData.class;
    }
}
