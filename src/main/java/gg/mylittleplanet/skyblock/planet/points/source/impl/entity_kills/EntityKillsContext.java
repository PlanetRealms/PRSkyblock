package gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class EntityKillsContext extends PlanetPlayerPointsContext {
    private final @NotNull EntityType entityType;

    public EntityKillsContext(double points,
                              double amplifiedPoints,
                              int count,
                              @NotNull UUID playerId,
                              double multiplier,
                              @NotNull EntityType entityType) {
        super(points, amplifiedPoints, count, playerId, multiplier);
        this.entityType = entityType;
    }

    public EntityKillsContext(double points,
                              double amplifiedPoints,
                              int count,
                              @NotNull MLPPlayer mlpPlayer,
                              @NotNull EntityType entityType) {
        super(points, amplifiedPoints, count, mlpPlayer);
        this.entityType = entityType;
    }

    @Override
    public @NotNull PlanetPointsSourceType getSourceType() {
        return PlanetPointsSourceType.ENTITY_KILLS;
    }
}