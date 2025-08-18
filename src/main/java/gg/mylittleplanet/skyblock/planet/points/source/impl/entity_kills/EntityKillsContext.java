package gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import lombok.Getter;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

@Getter
public class EntityKillsContext extends PlanetPointsContext {
    private final @NotNull EntityType entityType;

    public EntityKillsContext(int points, @NotNull EntityType entityType) {
        super(points);
        this.entityType = entityType;
    }
}