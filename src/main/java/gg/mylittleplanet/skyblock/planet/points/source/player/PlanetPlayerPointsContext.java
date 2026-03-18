package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.momentum.MomentumData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public abstract class PlanetPlayerPointsContext extends PlanetPointsContext {
    private final @NotNull UUID playerId;
    private final float multiplier;

    public PlanetPlayerPointsContext(float points, float amplifiedPoints, int count, @NotNull UUID playerId, float multiplier) {
        super(points, amplifiedPoints, count);

        this.playerId = playerId;
        this.multiplier = multiplier;
    }

    public PlanetPlayerPointsContext(float points, float amplifiedPoints, int count, @NotNull MLPPlayer mlpPlayer) {
        super(points, amplifiedPoints, count);

        this.playerId = mlpPlayer.getPlayerId();

        final MomentumData momentumData = mlpPlayer.getMomentumData();
        this.multiplier = (momentumData.hasBooster() ? momentumData.getMomentumBooster().multiplier() : 1.0f);
    }

    @Override
    public float getPoints() {
        return super.getPoints() * this.multiplier;
    }
}