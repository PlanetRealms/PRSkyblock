package gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills;

import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

@Getter
public class EntityKillsContext extends PlanetPlayerPointsContext {
    private final @NotNull EntityType entityType;

    public EntityKillsContext(double points, int count, @NotNull MLPPlayer player, @NotNull EntityType entityType) {
        super(points, count, player);
        this.entityType = entityType;
    }
}