package gg.mylittleplanet.skyblock.planet.points;

import gg.mylittleplanet.morphia.annotations.*;
import gg.mylittleplanet.morphia.utils.IndexDirection;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@Entity
@Getter
@AllArgsConstructor
public class PlanetPoints {
    private @NotNull HashMap<@NotNull PlanetPointsSourceType, @NotNull PlanetPointsSource<?>> sources;
    @Indexed(value = IndexDirection.DESC)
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

        // Delegate to the specific source to handle the context
        sourceInstance.addPoints(data, context);

        this.totalPoints = this.calculateTotalPoints();

        MLPSkyblock.INSTANCE.getPlanetLeaderboardManager().modifyEntry(RemotePlanetData.of(data));
    }

    public int calculateTotalPoints() {
        return sources.values().stream()
                .mapToInt(PlanetPointsSource::getTotalPoints)
                .sum();
    }

    public int getPointsForSource(@NotNull PlanetPointsSourceType sourceType) {
        return sources.computeIfAbsent(
                sourceType,
                k -> sourceType.getNewSourceSupplier().get()
        ).getTotalPoints();
    }
}