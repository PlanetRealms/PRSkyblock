package com.planetrealms.skyblock.planet.points.source.impl.items_smelted;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.player.PlanetPlayerPointsSkillSource;
import com.planetrealms.skyblock.planet.points.source.player.PlayerPointStats;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.text.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class ItemsSmeltedSource extends PlanetPlayerPointsSkillSource<String, ItemsSmeltedContext> {

    public ItemsSmeltedSource() {
        this(new HashMap<>());
    }

    public ItemsSmeltedSource(@NotNull Map<@NotNull String, @NotNull PlayerPointStats> stats) {
        super(PlanetPointsSourceType.ITEMS_SMELTED, PlanetSkillType.SMELTING, stats);
    }

    @Override
    protected @NotNull String getKeyFromContext(@NotNull ItemsSmeltedContext context) {
        return context.getMaterial().name();
    }

    @Override
    public @NotNull String getSubtype(@NotNull String key, @NotNull ItemsSmeltedContext context) {
        return WordUtils.capitalizeFully(context.getMaterial().name().replace("_", " "));
    }
}