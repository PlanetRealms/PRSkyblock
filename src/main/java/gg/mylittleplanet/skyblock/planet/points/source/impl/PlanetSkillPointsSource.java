package gg.mylittleplanet.skyblock.planet.points.source.impl;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.PointStats;
import gg.mylittleplanet.skyblock.planet.skills.SkillLevelManager;
import gg.mylittleplanet.skyblock.planet.skills.event.PlanetSkillLevelUpEvent.SkillType;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public abstract class PlanetSkillPointsSource<K, C extends PlanetPointsContext>
        extends PlanetPointsPointStatsSource<K, C> {
    private final @NotNull SkillType skillType;

    public PlanetSkillPointsSource(@NotNull PlanetPointsSourceType type, @NotNull SkillType skillType) {
        this(type, skillType, new HashMap<>());
    }

    public PlanetSkillPointsSource(@NotNull PlanetPointsSourceType type,
                                   @NotNull SkillType skillType,
                                   @NotNull Map<K, PointStats> stats) {
        super(type, stats);
        this.skillType = skillType;
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull C context) {
        super.addPoints(data, context);

        final K key = this.getKeyFromContext(context);
        final int points = context.getPoints();

        final SkillLevelManager levelManager = this.getSkillLevelManager(key);

        final PointStats stats = this.stats.getOrDefault(key, PointStats.EMPTY);
        final int previous = stats.points();
        final int previousLevel = levelManager.getLevel(previous).level();

        final int newXp = previous + points;
        final int newLevel = levelManager.getLevel(newXp).level();

        this.tryLevelUp(
                data,
                previousLevel,
                newLevel,
                skillType,
                WordUtils.capitalizeFully(this.getSubtype(key, context))
        );
    }

    public abstract @Nullable SkillLevelManager getSkillLevelManager(@NotNull K key);

    public abstract @NotNull String getSubtype(@NotNull K key, @NotNull C context);
}

