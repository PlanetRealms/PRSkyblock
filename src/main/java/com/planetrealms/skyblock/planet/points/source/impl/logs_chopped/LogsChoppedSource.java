package com.planetrealms.skyblock.planet.points.source.impl.logs_chopped;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import com.planetrealms.skyblock.planet.points.source.player.PlayerPointStats;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.text.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class LogsChoppedSource extends PlanetPlayerPointsSkillSource<String, LogsChoppedContext> {

    public LogsChoppedSource() {
        this(new HashMap<>());
    }

    public LogsChoppedSource(@NotNull Map<@NotNull String, @NotNull PlayerPointStats> stats) {
        super(PlanetPointsSourceType.LOGS_CHOPPED, PlanetSkillType.WOODCUTTING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull LogsChoppedContext context) {
        return context.getMaterial().name();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull LogsChoppedContext context) {
        return WordUtils.capitalizeFully(context.getMaterial().name().replace("_", " "));
    }
}