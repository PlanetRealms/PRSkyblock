package gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken;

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

import static gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig.Skills.BLOCKS_BROKEN_CONFIG;

public class BlocksBrokenSource extends PlanetSkillPointsSource<String, BlocksBrokenContext> {

    public BlocksBrokenSource() {
        this(new HashMap<>());
    }

    public BlocksBrokenSource(@NotNull Map<String, PointStats> stats) {
        super(PlanetPointsSourceType.BLOCKS_BROKEN, PlanetSkillLevelUpEvent.SkillType.MINING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull BlocksBrokenContext context) {
        return context.getMaterial().name();
    }

    @Override
    public @Nullable SkillLevelManager getSkillLevelManager(@NotNull String key) {
        if (!BLOCKS_BROKEN_CONFIG.containsKey(key))
            return null;
        return BLOCKS_BROKEN_CONFIG.get(key).levelManager();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull BlocksBrokenContext context) {
        return WordUtils.capitalizeFully(context.getMaterial().name().replace("_", " "));
    }
}