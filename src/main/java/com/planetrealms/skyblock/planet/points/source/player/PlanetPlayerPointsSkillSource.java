package com.planetrealms.skyblock.planet.points.source.player;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsPointStatsSource;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.skills.PlanetSkillSubtypeConfig;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.planet.skills.level.PlanetSkillLevelManager;
import lombok.ToString;
import com.planetrealms.text.WordUtils;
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
        final String source = context.getPlayerId().toString();

        final HashMap<String, Integer> counts = new HashMap<>(oldVal.getCountsFromSources());
        counts.put(source, counts.getOrDefault(source, 0) + context.getCount());

        final float pointsToAdd = context.getPoints();

        final HashMap<String, Float> points = new HashMap<>(oldVal.getPointsFromSources());
        points.put(source, points.getOrDefault(source, 0.0f) + pointsToAdd);

        return new PlayerPointStats(points, counts);
    }

    @Override
    public void addPoints(@NotNull PlanetData data, @NotNull C context) {
        this.handleLevelUp(data, context);
        super.addPoints(data, context);
    }

    protected void handleLevelUp(@NotNull PlanetData data, @NotNull C context) {
        final K key = this.getKeyFromContext(context);
        final int amount = context.getCount();

        final PlanetSkillLevelManager levelManager = this.getSkillLevelManager(key);
        if (levelManager == null) return;

        final PlayerPointStats stats = this.statsMap.getOrDefault(key, PlayerPointStats.EMPTY);
        final int previous = stats.getCount();
        final int previousLevel = levelManager.getLevel(previous).level();

        final int newAmount = previous + amount;
        final int newLevel = levelManager.getLevel(newAmount).level();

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
     * @implNote IF KEY IS NOT STRING, THIS METHOD SHOULD BE OVERRIDDEN!
     * @throws UnsupportedOperationException if key is not String and method is not overridden.
     */
    public @Nullable PlanetSkillLevelManager getSkillLevelManager(@NotNull K key) {
        if (key.getClass() != String.class)
            throw new UnsupportedOperationException("This method must be overridden for non-String keys.");
        final PlanetSkillSubtypeConfig config = PRSkyblock.INSTANCE.getPlanetSkillManager().get(skillType).subtypeConfigs().get(key);
        if (config == null)
            return null;
        return config.levelManager();
    }

    public abstract @NotNull String getSubtype(@NotNull K key, @NotNull C context);
}

