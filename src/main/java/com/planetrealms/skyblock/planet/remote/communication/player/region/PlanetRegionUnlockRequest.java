package com.planetrealms.skyblock.planet.remote.communication.player.region;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
@NotNullByDefault
public final class PlanetRegionUnlockRequest extends PlanetPlayerRequest<@Nullable RemotePlanetData> {
    private final String regionId;

    public PlanetRegionUnlockRequest(UUID planetId,
                                     UUID playerId,
                                     String regionId) {
        super(planetId, playerId);
        this.regionId = regionId;
    }

    @Override
    public Type getResponseType() {
        return RemotePlanetData.class;
    }
}
