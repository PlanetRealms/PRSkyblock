package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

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

public class BlocksBrokenSource extends PlanetPlayerPointsSkillSource<String, BlocksBrokenContext> {

    public BlocksBrokenSource() {
        this(new HashMap<>());
    }

    public BlocksBrokenSource(@NotNull Map<@NotNull String, @NotNull PlayerPointStats> stats) {
        super(PlanetPointsSourceType.BLOCKS_BROKEN, PlanetSkillType.MINING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull BlocksBrokenContext context) {
        return context.getMaterial().name();
    }

    @Override
    public @Nullable PlanetSkillLevelManager getSkillLevelManager(@NotNull String key) {
        final PlanetSkillSubtypeConfig config = MLPSkyblock.INSTANCE.getPlanetSkillManager().get(PlanetSkillType.MINING).subtypeConfigs().get(key);
        if (config == null)
            return null;
        return config.levelManager();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull BlocksBrokenContext context) {
        return WordUtils.capitalizeFully(context.getMaterial().name().replace("_", " "));
    }
}