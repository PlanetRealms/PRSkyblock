package gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed;

import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@Getter
public class CropsFarmedContext extends PlanetPlayerPointsContext {
    private final @NotNull Material material;

    public CropsFarmedContext(double points, int count, @NotNull MLPPlayer player, @NotNull Material material) {
        super(points, count, player);
        this.material = material;
    }
}