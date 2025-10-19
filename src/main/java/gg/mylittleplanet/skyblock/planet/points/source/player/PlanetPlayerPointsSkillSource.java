package gg.mylittleplanet.skyblock.planet.points.source.player;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsPointStatsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.skills.level.PlanetSkillLevelManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.ToString;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

@ToString(callSuper = true)
public abstract class PlanetPlayerPointsSkillSource<K, C extends PlanetPlayerPointsContext>
        extends PlanetPointsPointStatsSource<K, PlayerPointStats, C> {
    private final @NotNull PlanetSkillType skillType;

    public PlanetPlayerPointsSkillSource(@NotNull PlanetPointsSourceType type,
                                         @NotNull PlanetSkillType skillType,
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
        final MLPPlayer mlpPlayer = context.getPlayer();
        final String source = mlpPlayer.getPlayerId().toString();

        final HashMap<String, Integer> counts = new HashMap<>(oldVal.getCountsFromSources());
        counts.put(source, counts.getOrDefault(source, 0) + 1);

        final double pointsToAdd = context.getPoints();

        final HashMap<String, Double> points = new HashMap<>(oldVal.getPointsFromSources());
        points.put(source, points.getOrDefault(source, 0.0) + pointsToAdd);

        return new PlayerPointStats(points, counts);
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull C context) {
        this.handleLevelUp(data, context);
        super.addPoints(data, context);
    }

    protected void handleLevelUp(@NotNull PlanetData data, @NotNull C context) {
        final K key = this.getKeyFromContext(context);
        final double points = context.getPoints();

        final PlanetSkillLevelManager levelManager = this.getSkillLevelManager(key);
        if (levelManager == null) return;

        final PlayerPointStats stats = this.statsMap.getOrDefault(key, PlayerPointStats.EMPTY);
        final double previous = stats.getPoints();
        final int previousLevel = levelManager.getLevel(previous).level();

        final double newXp = previous + points;
        final int newLevel = levelManager.getLevel(newXp).level();

        this.tryLevelUp(
                data,
                previousLevel,
                newLevel,
                skillType,
                WordUtils.capitalizeFully(this.getSubtype(key, context))
        );
    }

    /**
     * Gets the skill level manager for the given key.
     *
     * @param key The key.
     * @return The skill level manager, or null if not found.
     * @implNote If key is not string, this method should be overridden!
     */
    public @Nullable PlanetSkillLevelManager getSkillLevelManager(@NotNull K key) {
        final PlanetSkillSubtypeConfig config = MLPSkyblock.INSTANCE.getPlanetSkillManager().get(skillType).subtypeConfigs().get(key);
        if (config == null)
            return null;
        return config.levelManager();
    }

    public abstract @NotNull String getSubtype(@NotNull K key, @NotNull C context);
}

