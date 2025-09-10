package gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.skills.level.PlanetSkillLevelManager;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class CropsFarmedSource extends PlanetPlayerPointsSkillSource<String, CropsFarmedContext> {

    public CropsFarmedSource() {
        this(new HashMap<>());
    }

    public CropsFarmedSource(@NotNull Map<@NotNull String, @NotNull PlayerPointStats> stats) {
        super(PlanetPointsSourceType.CROPS_FARMED, PlanetSkillType.FARMING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull CropsFarmedContext context) {
        return context.getMaterial().name();
    }

    @Override
    public @Nullable PlanetSkillLevelManager getSkillLevelManager(@NotNull String key) {
        final PlanetSkillSubtypeConfig config = MLPSkyblock.INSTANCE.getPlanetSkillManager().get(PlanetSkillType.FARMING).subtypeConfigs().get(key);
        if (config == null)
            return null;
        return config.levelManager();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull CropsFarmedContext context) {
        return WordUtils.capitalizeFully(context.getMaterial().name().replace("_", " "));
    }
}