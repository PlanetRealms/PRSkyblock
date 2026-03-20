package gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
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
                              @NotNull MLPPlayer mlpPlayer,
                              @NotNull Material material) {
        super(points, amplifiedPoints, count, mlpPlayer);
        this.material = material;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.CROPS_FARMED;
    }
}