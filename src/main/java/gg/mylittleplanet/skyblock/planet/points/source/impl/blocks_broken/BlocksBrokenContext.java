package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@Getter
public class BlocksBrokenContext extends PlanetPlayerPointsContext {
    private final @NotNull Material material;

    public BlocksBrokenContext(double points, int count, @NotNull MLPPlayer player, @NotNull Material material) {
        super(points, count, player);
        this.material = material;
    }
}