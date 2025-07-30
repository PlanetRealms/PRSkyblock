package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class BlocksBrokenContext extends PlanetPointsContext {
    private final @NotNull String material;

    public BlocksBrokenContext(int points, @NotNull String material) {
        super(points);
        this.material = material;
    }
}