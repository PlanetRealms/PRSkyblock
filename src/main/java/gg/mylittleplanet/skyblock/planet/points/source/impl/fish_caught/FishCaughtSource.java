package gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class FishCaughtSource extends PlanetPlayerPointsSkillSource<String, FishCaughtContext> {

    public FishCaughtSource() {
        this(new HashMap<>());
    }

    public FishCaughtSource(@NotNull Map<@NotNull String, @NotNull PlayerPointStats> stats) {
        super(PlanetPointsSourceType.FISH_CAUGHT, PlanetSkillType.FISHING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull FishCaughtContext context) {
        return context.getFishType().name();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull FishCaughtContext context) {
        return WordUtils.capitalizeFully(context.getFishType().name().replace("_", " "));
    }
}