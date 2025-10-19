package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public abstract class PlanetPlayerPointsContext extends PlanetPointsContext {
    private final @NotNull MLPPlayer player;

    public PlanetPlayerPointsContext(double points, int count, @NotNull MLPPlayer player) {
        super(
                // FIXME do this in the method instead. Can override it
                points * (player.getMomentumData().hasBooster() ? player.getMomentumData().getMomentumBooster().multiplier() : 1.0),
                count
        );

        this.player = player;
    }
}