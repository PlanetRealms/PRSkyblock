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
                              int count,
                              @NotNull UUID playerId,
                              float multiplier,
                              @NotNull Material material) {
        super(points, count, playerId, multiplier);
        this.material = material;
    }

    public CropsFarmedContext(float points,
                              int count,
                              @NotNull PRPlayer prPlayer,
                              @NotNull Material material) {
        super(points, count, prPlayer);
        this.material = material;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.CROPS_FARMED;
    }
}