package gg.mylittleplanet.skyblock.planet.crops;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.protocol.location.LocationData;
import lombok.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

@Getter
@Entity
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Setter
public class PlanetCrop {
    private @NotNull LocationData locationData;
    private @NotNull CropType cropType;

    @Override
    public boolean equals(@Nullable Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        final PlanetCrop that = (PlanetCrop) object;
        return Objects.equals(this.locationData, that.locationData)
                && Objects.equals(this.cropType, that.cropType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.locationData, this.cropType);
    }
}
