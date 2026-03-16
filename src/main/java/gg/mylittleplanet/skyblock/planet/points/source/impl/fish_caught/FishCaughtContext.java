package gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class FishCaughtContext extends PlanetPlayerPointsContext {
    private final @NotNull Material fishType;

    public FishCaughtContext(double points,
                             double amplifiedPoints,
                             int count,
                             @NotNull UUID playerId,
                             double multiplier,
                             @NotNull Material fishType) {
        super(points, amplifiedPoints, count, playerId, multiplier);
        this.fishType = fishType;
    }

    public FishCaughtContext(double points,
                             double amplifiedPoints,
                             int count,
                             @NotNull MLPPlayer mlpPlayer,
                             @NotNull Material fishType) {
        super(points, amplifiedPoints, count, mlpPlayer);
        this.fishType = fishType;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.FISH_CAUGHT;
    }
}