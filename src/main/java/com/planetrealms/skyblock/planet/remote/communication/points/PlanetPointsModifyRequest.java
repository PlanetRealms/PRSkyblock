package com.planetrealms.skyblock.planet.remote.communication.points;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsContext;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.remote.communication.PlanetRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class PlanetPointsModifyRequest extends PlanetRequest<Boolean> {
    private final @NotNull PlanetPointsSourceType sourceType;
    private final @NotNull PlanetPointsContext context;

    public PlanetPointsModifyRequest(@NotNull UUID planetId,
                                         @NotNull PlanetPointsSourceType sourceType,
                                         @NotNull PlanetPointsContext context) {
        super(planetId);
        this.sourceType = sourceType;
        this.context = context;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
