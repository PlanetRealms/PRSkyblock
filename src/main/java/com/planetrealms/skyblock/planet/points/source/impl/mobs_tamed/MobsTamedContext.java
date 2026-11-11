package com.planetrealms.skyblock.planet.points.source.impl.mobs_tamed;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class MobsTamedContext extends PlanetPlayerPointsContext {
    private final @NotNull EntityType entityType;

    public MobsTamedContext(float points,
                              float amplifiedPoints,
                              int count,
                              @NotNull UUID playerId,
                              float multiplier,
                              @NotNull EntityType entityType) {
        super(points, amplifiedPoints, count, playerId, multiplier);
        this.entityType = entityType;
    }

    public MobsTamedContext(float points,
                              float amplifiedPoints,
                              int count,
                              @NotNull PRPlayer prPlayer,
                              @NotNull EntityType entityType) {
        super(points, amplifiedPoints, count, prPlayer);
        this.entityType = entityType;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.MOBS_TAMED;
    }
}