package gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import gg.mylittleplanet.skyblock.planet.points.source.impl.PlanetSkillPointsSource;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevelManager;
import gg.mylittleplanet.skyblock.planet.skills.event.PlanetSkillLevelUpEvent;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import static gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig.Skills.ENTITY_KILLS_CONFIG;

public class EntityKillsSource extends PlanetSkillPointsSource<String, EntityKillsContext> {

    public EntityKillsSource() {
        this(new HashMap<>());
    }

    public EntityKillsSource(@NotNull Map<String, PointStats> stats) {
        super(PlanetPointsSourceType.ENTITY_KILLS, PlanetSkillLevelUpEvent.SkillType.SLAYING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull EntityKillsContext context) {
        return context.getEntityType().name();
    }

    @Override
    public @Nullable SkillLevelManager getSkillLevelManager(@NotNull String key) {
        if (!ENTITY_KILLS_CONFIG.containsKey(key))
            return null;
        return ENTITY_KILLS_CONFIG.get(key).levelManager();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull EntityKillsContext context) {
        return WordUtils.capitalizeFully(context.getEntityType().name().replace("_", " "));
    }
}