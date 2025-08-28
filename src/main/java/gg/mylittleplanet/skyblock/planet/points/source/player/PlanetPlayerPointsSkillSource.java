package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsPointStatsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import gg.mylittleplanet.skyblock.planet.skills.level.SkillLevelManager;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public abstract class PlanetPlayerPointsSkillSource<K, C extends PlanetPlayerPointsContext>
        extends PlanetPointsPointStatsSource<K, PlayerPointStats, C> {
    private final @NotNull SkillType skillType;

    public PlanetPlayerPointsSkillSource(@NotNull PlanetPointsSourceType type,
                                         @NotNull SkillType skillType,
                                         @NotNull Map<@NotNull K, @NotNull PlayerPointStats> stats) {
        super(type, stats);
        this.skillType = skillType;
    }

    @Override
    protected @NotNull PlayerPointStats getEmptyValue() {
        return PlayerPointStats.EMPTY;
    }

    @Override
    protected @NotNull PlayerPointStats updateValue(@NotNull PlayerPointStats oldVal, @NotNull C context) {
        final UUID sourceId = context.getPlayer().getPlayerId();
        final String sourceIdStr = sourceId.toString();

        final HashMap<String, Integer> counts = new HashMap<>(oldVal.getCountsFromSources());
        counts.put(sourceIdStr, counts.getOrDefault(sourceIdStr, 0) + 1);

        final HashMap<String, Integer> points = new HashMap<>(oldVal.getPointsFromSources());
        points.put(sourceIdStr, points.getOrDefault(sourceIdStr, 0) + context.getPoints());

        return new PlayerPointStats(points, counts);
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull C context) {
        super.addPoints(data, context);
        this.handleLevelUp(data, context);
    }

    protected void handleLevelUp(@NotNull PlanetData data, @NotNull C context) {
        final K key = this.getKeyFromContext(context);
        final int points = context.getPoints();

        final SkillLevelManager levelManager = this.getSkillLevelManager(key);
        if (levelManager == null) return;

        final PlayerPointStats stats = this.statsMap.getOrDefault(key, PlayerPointStats.EMPTY);
        final int previous = stats.getPoints();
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

