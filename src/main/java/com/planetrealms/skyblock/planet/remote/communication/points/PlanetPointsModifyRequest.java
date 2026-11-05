package com.planetrealms.skyblock.planet.remote.communication.points;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsContext;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.remote.communication.PlanetRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

@Getter
@NotNullByDefault
public class PlanetPointsModifyRequest extends PlanetRequest<Boolean> {
    private final PlanetPointsSourceType sourceType;
    private final PlanetPointsContext context;

    public PlanetPointsModifyRequest(UUID planetId,
                                     PlanetPointsSourceType sourceType,
                                     PlanetPointsContext context) {
        super(planetId);
        this.sourceType = sourceType;
        this.context = context;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
