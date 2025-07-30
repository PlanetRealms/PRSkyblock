package gg.mylittleplanet.skyblock.planet.points;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PlanetPoints {
    private Map<String, PlanetPointsSource<?>> sources;

    @SuppressWarnings("unchecked")
    public <T extends PlanetPointsContext> void addPoints(@NotNull PlanetPointsSourceType sourceType, @NotNull T context) {
        System.out.println("SOURCES = " + sources);

        // Get or create the source instance
        final PlanetPointsSource<T> sourceInstance = (PlanetPointsSource<T>) sources.computeIfAbsent(
                sourceType.name(),
                k -> sourceType.getNewSourceSupplier().get()
        );

        // Delegate to the specific source to handle the context
        sourceInstance.addPoints(context);
    }

    public int getTotalPoints() {
        return sources.values().stream()
                .mapToInt(PlanetPointsSource::getTotalPoints)
                .sum();
    }

    public int getPointsForSource(@NotNull PlanetPointsSourceType sourceType) {
        return sources.computeIfAbsent(
                sourceType.name(),
                k -> sourceType.getNewSourceSupplier().get()
        ).getTotalPoints();
    }
}