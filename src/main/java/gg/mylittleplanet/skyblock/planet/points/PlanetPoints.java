package gg.mylittleplanet.skyblock.planet.points;

import gg.mylittleplanet.morphia.annotations.*;
import gg.mylittleplanet.morphia.utils.IndexDirection;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@Entity
@AllArgsConstructor
public class PlanetPoints {
    private @NotNull HashMap<@NotNull PlanetPointsSourceType, @NotNull PlanetPointsSource<?>> sources;
    @Indexed(value = IndexDirection.DESC)
    @Getter
    private int totalPoints;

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

        final LeaderboardManager leaderboardManager = MLPSkyblock.INSTANCE.getLeaderboardManager();

        final int points = this.calculateTotalPoints() + context.getPoints();

        leaderboardManager.modifyEntry(
                LeaderboardType.PLANET_TOTAL_POINTS,
                LeaderboardEntry.fromPlanet(data),
                points
        );

        final LeaderboardType leaderboardType = switch (sourceType) {
            case CROPS_FARMED -> LeaderboardType.PLANET_FARMING;
            case ENTITY_KILLS -> LeaderboardType.PLANET_SLAYING;
            case BLOCKS_BROKEN -> LeaderboardType.PLANET_MINING;
        };

        final SkillType skillType = SkillType.fromLeaderboardType(leaderboardType);

        final int previousSkillPoints = sourceInstance.getTotalPoints();
        final int newSkillPoints = previousSkillPoints + context.getPoints();

        leaderboardManager.modifyEntry(
                leaderboardType,
                LeaderboardEntry.fromPlanet(data, skillType),
                newSkillPoints
        );

        // Delegate to the specific source to handle the context
        sourceInstance.addPoints(data, context);
        this.totalPoints = points;
    }

    public int calculateTotalPoints() {
        return sources.values().stream()
                .mapToInt(PlanetPointsSource::getTotalPoints)
                .sum();
    }

    public @NotNull PlanetPointsSource<?> getSource(@NotNull PlanetPointsSourceType source) {
        return sources.computeIfAbsent(
                source,
                k -> source.getNewSourceSupplier().get()
        );
    }
}