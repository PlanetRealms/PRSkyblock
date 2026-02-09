package gg.mylittleplanet.skyblock.planet.advertisement;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@AllArgsConstructor
@Data
@Entity(value = "planets.ad_entries", useDiscriminator = false)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public final class PlanetAdvertisementEntry {
    @Id
    private @NotNull UUID planetId;
    private @NotNull String planetName;
    private long bid;
}
