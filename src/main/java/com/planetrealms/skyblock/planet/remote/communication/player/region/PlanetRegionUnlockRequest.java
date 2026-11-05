package com.planetrealms.skyblock.planet.remote.communication.player.region;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRPCRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
public final class PlanetRegionUnlockRequest extends PlanetPlayerRPCRequest<@Nullable RemotePlanetData> {
    private final @NotNull String regionId;

    public PlanetRegionUnlockRequest(@NotNull UUID planetId,
                                          @NotNull UUID playerId,
                                          @NotNull String regionId) {
        super(planetId, playerId);
        this.regionId = regionId;
    }

    @Override
    public @NotNull Type getResponseType() {
        return RemotePlanetData.class;
    }
}
