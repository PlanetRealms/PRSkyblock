package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.skills.SkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import gg.mylittleplanet.skyblock.planet.skills.level.SkillLevelManager;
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
        super(PlanetPointsSourceType.BLOCKS_BROKEN, SkillType.MINING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull BlocksBrokenContext context) {
        return context.getMaterial().name();
    }

    @Override
    public @Nullable SkillLevelManager getSkillLevelManager(@NotNull String key) {
        final SkillSubtypeConfig config = MLPSkyblock.INSTANCE.getSkillManager().get(SkillType.MINING).subtypeConfigs().get(key);
        if (config == null)
            return null;
        return config.levelManager();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull BlocksBrokenContext context) {
        return WordUtils.capitalizeFully(context.getMaterial().name().replace("_", " "));
    }
}