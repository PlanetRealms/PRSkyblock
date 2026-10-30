package com.planetrealms.skyblock.planet.points.source.impl.entity_kills;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class EntityKillsContext extends PlanetPlayerPointsContext {
    private final @NotNull EntityType entityType;

    public EntityKillsContext(float points,
                              int count,
                              @NotNull UUID playerId,
                              float multiplier,
                              @NotNull EntityType entityType) {
        super(points, count, playerId, multiplier);
        this.entityType = entityType;
    }

    public EntityKillsContext(float points,
                              int count,
                              @NotNull PRPlayer prPlayer,
                              @NotNull EntityType entityType) {
        super(points, count, prPlayer);
        this.entityType = entityType;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.ENTITY_KILLS;
    }
}