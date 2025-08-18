package gg.mylittleplanet.skyblock.planet.points;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Field;
import gg.mylittleplanet.morphia.annotations.Index;
import gg.mylittleplanet.morphia.annotations.Indexes;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

import static gg.mylittleplanet.morphia.utils.IndexType.DESC;

@Entity
@Getter
@AllArgsConstructor
@Indexes({
        @Index(fields = @Field(value = "totalPoints", type = DESC)),
})
public class PlanetPoints {
    private @NotNull HashMap<@NotNull PlanetPointsSourceType, @NotNull PlanetPointsSource<?>> sources;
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