package gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class EntityKillsSource extends PlanetPlayerPointsSkillSource<String, EntityKillsContext> {

    public EntityKillsSource() {
        this(new HashMap<>());
    }

    public EntityKillsSource(@NotNull Map<@NotNull String, @NotNull PlayerPointStats> stats) {
        super(PlanetPointsSourceType.ENTITY_KILLS, PlanetSkillType.SLAYING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull EntityKillsContext context) {
        return context.getEntityType().name();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull EntityKillsContext context) {
        return WordUtils.capitalizeFully(context.getEntityType().name().replace("_", " "));
    }
}