package gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed;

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

import static gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig.Skills.CROPS_FARMED_CONFIG;

public class CropsFarmedSource extends PlanetSkillPointsSource<String, CropsFarmedContext> {

    public CropsFarmedSource() {
        this(new HashMap<>());
    }

    public CropsFarmedSource(@NotNull Map<String, PointStats> stats) {
        super(PlanetPointsSourceType.CROPS_FARMED, PlanetSkillLevelUpEvent.SkillType.FARMING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull CropsFarmedContext context) {
        return context.getMaterial().name();
    }

    @Override
    public @Nullable SkillLevelManager getSkillLevelManager(@NotNull String key) {
        if (!CROPS_FARMED_CONFIG.containsKey(key))
            return null;
        return CROPS_FARMED_CONFIG.get(key).levelManager();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull CropsFarmedContext context) {
        return WordUtils.capitalizeFully(context.getMaterial().name().replace("_", " "));
    }
}