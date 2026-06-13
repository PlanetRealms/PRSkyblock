package com.planetrealms.skyblock.planet.points.source.impl.fish_caught;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class FishCaughtContext extends PlanetPlayerPointsContext {
    private final @NotNull Material fishType;

    public FishCaughtContext(float points,
                             float amplifiedPoints,
                             int count,
                             @NotNull UUID playerId,
                             float multiplier,
                             @NotNull Material fishType) {
        super(points, amplifiedPoints, count, playerId, multiplier);
        this.fishType = fishType;
    }

    public FishCaughtContext(float points,
                             float amplifiedPoints,
                             int count,
                             @NotNull PRPlayer PRPlayer,
                             @NotNull Material fishType) {
        super(points, amplifiedPoints, count, PRPlayer);
        this.fishType = fishType;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.FISH_CAUGHT;
    }
}