package com.planetrealms.skyblock.planet.points.source.impl.blocks_broken;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class BlocksBrokenContext extends PlanetPlayerPointsContext {
    private final @NotNull Material material;

    public BlocksBrokenContext(float points,
                               float amplifiedPoints,
                               int count,
                               @NotNull UUID playerId,
                               float multiplier,
                               @NotNull Material material) {
        super(points, amplifiedPoints, count, playerId, multiplier);
        this.material = material;
    }

    public BlocksBrokenContext(float points,
                               float amplifiedPoints,
                               int count,
                               @NotNull PRPlayer PRPlayer,
                               @NotNull Material material) {
        super(points, amplifiedPoints, count, PRPlayer);
        this.material = material;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.BLOCKS_BROKEN;
    }
}