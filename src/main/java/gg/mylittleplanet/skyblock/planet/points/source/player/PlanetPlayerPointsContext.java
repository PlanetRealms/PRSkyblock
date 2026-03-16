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
    private final double multiplier;

    public PlanetPlayerPointsContext(double points, double amplifiedPoints, int count, @NotNull UUID playerId, double multiplier) {
        super(points, amplifiedPoints, count);

        this.playerId = playerId;
        this.multiplier = multiplier;
    }

    public PlanetPlayerPointsContext(double points, double amplifiedPoints, int count, @NotNull MLPPlayer mlpPlayer) {
        super(points, amplifiedPoints, count);

        this.playerId = mlpPlayer.getPlayerId();

        final MomentumData momentumData = mlpPlayer.getMomentumData();
        this.multiplier = (momentumData.hasBooster() ? momentumData.getMomentumBooster().multiplier() : 1.0);
    }

    @Override
    public double getPoints() {
        return super.getPoints() * this.multiplier;
    }
}