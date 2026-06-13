package com.planetrealms.skyblock.planet.season;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Entity
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Getter
public final class SeasonalPlanetData {
    private @NotNull PlanetPoints points;
}
