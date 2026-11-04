package com.planetrealms.skyblock.planet.remote.event.points;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsContext;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class ForwardPlanetPointsModifyEvent extends ForwardPlanetEvent<Boolean> {
    private final @NotNull PlanetPointsSourceType sourceType;
    private final @NotNull PlanetPointsContext context;

    public ForwardPlanetPointsModifyEvent(@NotNull UUID planetId,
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
