package com.planetrealms.skyblock.planet.points.source.impl.crops_farmed;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class CropsFarmedContext extends PlanetPlayerPointsContext {
    private final @NotNull Material material;

    public CropsFarmedContext(float points,
                              float amplifiedPoints,
                              int count,
                              @NotNull UUID playerId,
                              float multiplier,
                              @NotNull Material material) {
        super(points, amplifiedPoints, count, playerId, multiplier);
        this.material = material;
    }

    public CropsFarmedContext(float points,
                              float amplifiedPoints,
                              int count,
                              @NotNull PRPlayer PRPlayer,
                              @NotNull Material material) {
        super(points, amplifiedPoints, count, PRPlayer);
        this.material = material;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.CROPS_FARMED;
    }
}