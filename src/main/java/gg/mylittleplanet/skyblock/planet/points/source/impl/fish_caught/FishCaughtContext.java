package gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught;

import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@Getter
public class FishCaughtContext extends PlanetPlayerPointsContext {
    private final @NotNull Material fishType;

    public FishCaughtContext(double points, int count, @NotNull MLPPlayer player, @NotNull Material fishType) {
        super(points, count, player);
        this.fishType = fishType;
    }
}