package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.momentum.MomentumData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public abstract class PlanetPlayerPointsContext extends PlanetPointsContext {
    private final @NotNull MLPPlayer player;

    public PlanetPlayerPointsContext(double points, int count, @NotNull MLPPlayer player) {
        super(points, count);

        this.player = player;
    }

    @Override
    public double getPoints() {
        final MomentumData momentumData = this.player.getMomentumData();
        return super.getPoints() * (momentumData.hasBooster() ? momentumData.getMomentumBooster().multiplier() : 1.0);
    }
}