package com.planetrealms.skyblock.planet.activity.tracker;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.planet.activity.record.DistanceRecord;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@NotNullByDefault
public class TravelActivityTracker {
    private final List<DistanceRecord> distances = new ArrayList<>();

    public TravelActivityTracker(TravelActivityTracker other) {
        for (DistanceRecord r : other.distances) {
            this.distances.add(r.copy());
        }
    }

    public TravelActivityTracker copy() {
        return new TravelActivityTracker(this);
    }

    public void recordDistance(@Nullable EntityType vehicle, boolean swimming, boolean onIce, boolean continuous, long distance) {
        if (distance <= 0) return;
        for (DistanceRecord r : distances) {
            if (r.matches(vehicle, swimming, onIce, continuous)) {
                r.add(distance);
                return;
            }
        }
        distances.add(new DistanceRecord(vehicle, swimming, onIce, continuous, distance));
    }

    public long getDistance(@Nullable EntityType vehicle,
                            @Nullable Boolean swimming,
                            @Nullable Boolean onIce,
                            boolean continuous) {
        return distances.stream()
                .filter(r -> r.matchesQuery(vehicle, swimming, onIce, continuous))
                .mapToLong(DistanceRecord::getDistance)
                .sum();
    }
}
