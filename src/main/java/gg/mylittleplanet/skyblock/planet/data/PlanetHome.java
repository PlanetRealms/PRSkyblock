package gg.mylittleplanet.skyblock.planet.data;

import gg.mylittleplanet.skyblock.database.type.LocationData;
import org.jetbrains.annotations.NotNull;

public record PlanetHome(@NotNull LocationData location, boolean publicHome) {
}
