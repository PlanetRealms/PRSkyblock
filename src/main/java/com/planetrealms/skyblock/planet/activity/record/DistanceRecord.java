package com.planetrealms.skyblock.planet.activity.record;

import com.planetrealms.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
@NotNullByDefault
public class DistanceRecord {
    private @Nullable EntityType vehicle;
    private boolean swimming;
    private boolean onIce;
    private boolean continuous;
    private long distance;

    public boolean matches(@Nullable EntityType vehicle, boolean swimming, boolean onIce, boolean continuous) {
        return this.vehicle == vehicle
                && this.swimming == swimming
                && this.onIce == onIce
                && this.continuous == continuous;
    }

    public boolean matchesQuery(@Nullable EntityType vehicle,
                                @Nullable Boolean swimming,
                                @Nullable Boolean onIce,
                                boolean continuous) {
        if (vehicle != null) {
            return this.vehicle == vehicle && (!continuous || this.continuous);
        }
        if (Boolean.TRUE.equals(swimming)) {
            return this.swimming;
        }
        if (Boolean.TRUE.equals(onIce)) {
            return this.onIce;
        }
        return false;
    }

    public void add(long amount) {
        this.distance += amount;
    }

    public DistanceRecord copy() {
        return new DistanceRecord(vehicle, swimming, onIce, continuous, distance);
    }
}
