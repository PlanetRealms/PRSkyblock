package com.planetrealms.skyblock.planet.ore_generator;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.protocol.location.LocationData;
import lombok.*;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@Getter
@Entity
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Setter
public class PlanetOreGenerator {
    private @NotNull LocationData locationData;
    private @NotNull String oreGeneratorTypeStr;
    private int timeRemaining;

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        PlanetOreGenerator that = (PlanetOreGenerator) object;
        return Objects.equals(locationData, that.locationData)
                && Objects.equals(oreGeneratorTypeStr, that.oreGeneratorTypeStr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(locationData, oreGeneratorTypeStr);
    }
}
