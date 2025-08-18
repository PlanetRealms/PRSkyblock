package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@Getter
public class BlocksBrokenContext extends PlanetPointsContext {
    private final @NotNull Material material;

    public BlocksBrokenContext(int points, @NotNull Material material) {
        super(points);
        this.material = material;
    }
}