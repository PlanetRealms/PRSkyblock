package gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@Getter
public class CropsFarmedContext extends PlanetPointsContext {
    private final @NotNull Material material;

    public CropsFarmedContext(int points, int count, @NotNull Material material) {
        super(points, count);
        this.material = material;
    }
}