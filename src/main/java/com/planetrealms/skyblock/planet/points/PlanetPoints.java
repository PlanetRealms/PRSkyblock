package com.planetrealms.skyblock.planet.points;

import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Indexed;
import com.planetrealms.morphia.annotations.PostLoad;
import com.planetrealms.morphia.utils.IndexDirection;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsContext;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSource;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@Entity
@AllArgsConstructor
@ToString
public class PlanetPoints {
    private @NotNull HashMap<@NotNull PlanetPointsSourceType, @NotNull PlanetPointsSource<?>> sources;
    @Indexed(value = IndexDirection.DESC)
    @Getter
    private float totalPoints;
    @Getter
    private float bonusPoints;
    @Getter
    @Setter
    private float amplifiedPointsEarnedToday;
    @Getter
    private long amplifiedPointsTimestamp;

    public PlanetPoints() {
        this.sources = new HashMap<>();
    }

    @SuppressWarnings("unchecked")
    public <T extends PlanetPointsContext> void addPoints(@NotNull PlanetData data, @NotNull PlanetPointsSourceType sourceType, @NotNull T context) {
        // Get or create the source instance
        final PlanetPointsSource<T> sourceInstance = (PlanetPointsSource<T>) sources.computeIfAbsent(
                sourceType,
                k -> sourceType.getNewSourceSupplier().get()
        );

        final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();

        final float pointsToAdd = context.getPoints() + Math.max(data.getRemainingDailyAmplifiedPoints(), context.getAmplifiedPoints());
        final float points = this.calculateTotalPoints() + pointsToAdd;

        final AbstractLeaderboard leaderboard = leaderboardManager.getLeaderboard(LeaderboardType.PLANET_TOTAL_POINTS);
        if (leaderboard != null) {
            leaderboard.modifyEntry(
                    PlanetLeaderboardEntry.forPlanetPoints(data),
                    points
            );
        }

        final LeaderboardType leaderboardType = sourceType.getLeaderboardType();
        final PlanetSkillType skillType = PlanetSkillType.fromLeaderboardType(leaderboardType);

        final double previousSkillPoints = sourceInstance.getTotalPoints();
        final double newSkillPoints = previousSkillPoints + context.getPoints();

        final AbstractLeaderboard pointsLeaderboard = leaderboardManager.getLeaderboard(leaderboardType);
        if (pointsLeaderboard != null) {
            pointsLeaderboard.modifyEntry(
                    PlanetLeaderboardEntry.forPlanetPoints(data, skillType),
                    newSkillPoints
            );
        }

        // Delegate to the specific source to handle the context
        sourceInstance.addPoints(data, context);
        this.totalPoints = points;
        this.amplifiedPointsEarnedToday += pointsToAdd;
        this.amplifiedPointsTimestamp = TimeUtils.getNextDayStartTimestamp();
    }

    public float calculateTotalPoints() {
        return this.bonusPoints + (float)this.sources.values().stream()
                .mapToDouble(PlanetPointsSource::getTotalPoints)
                .sum();
    }

    public void addBonusPoints(float points) {
        this.bonusPoints += points;
        this.totalPoints += points;
    }

    public @NotNull PlanetPointsSource<?> getSource(@NotNull PlanetPointsSourceType source) {
        return sources.computeIfAbsent(
                source,
                k -> source.getNewSourceSupplier().get()
        );
    }

    @PostLoad
    void postPointsLoad() {
        if (System.currentTimeMillis() >= this.amplifiedPointsTimestamp)
            this.amplifiedPointsEarnedToday = 0.0f;
    }
}
