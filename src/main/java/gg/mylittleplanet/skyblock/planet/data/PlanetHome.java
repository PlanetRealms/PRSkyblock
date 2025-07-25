package gg.mylittleplanet.skyblock.planet.data;

import gg.mylittleplanet.skyblock.database.type.LocationData;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the home location of a planet.
 * This is used to determine where players spawn when they first join the planet
 * and where outside players are teleported when they warp to the planet.
 */
public record PlanetHome(@NotNull LocationData location, boolean publicHome) {
}
