package com.planetrealms.skyblock.planet.points.source.impl.items_smelted;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class ItemsSmeltedContext extends PlanetPlayerPointsContext {
    private final @NotNull Material material;

    public ItemsSmeltedContext(float points,
                               float amplifiedPoints,
                               int count,
                               @NotNull UUID playerId,
                               float multiplier,
                               @NotNull Material material) {
        super(points, amplifiedPoints, count, playerId, multiplier);
        this.material = material;
    }

    public ItemsSmeltedContext(float points,
                               float amplifiedPoints,
                               int count,
                               @NotNull PRPlayer prPlayer,
                               @NotNull Material material) {
        super(points, amplifiedPoints, count, prPlayer);
        this.material = material;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.ITEMS_SMELTED;
    }
}