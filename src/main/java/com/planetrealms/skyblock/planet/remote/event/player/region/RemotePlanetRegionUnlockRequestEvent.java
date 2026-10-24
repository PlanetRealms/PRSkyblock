package com.planetrealms.skyblock.planet.remote.event.player.region;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.event.player.RemotePlanetPlayerRPCEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
public final class RemotePlanetRegionUnlockRequestEvent extends RemotePlanetPlayerRPCEvent<@Nullable RemotePlanetData> {
    private final @NotNull String regionId;

    public RemotePlanetRegionUnlockRequestEvent(@NotNull UUID planetId,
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
