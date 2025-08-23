package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public abstract class PlanetPlayerPointsContext extends PlanetPointsContext {
    // FIXME this needs to be saved
    private final @NotNull MLPPlayer player;

    public PlanetPlayerPointsContext(int points, int count, @NotNull MLPPlayer player) {
        super(points, count);
        this.player = player;
    }
}