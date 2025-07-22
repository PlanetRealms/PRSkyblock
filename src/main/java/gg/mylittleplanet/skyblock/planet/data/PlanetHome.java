package gg.mylittleplanet.skyblock.planet.data;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public record PlanetHome(@NotNull Location location, boolean publicHome) {

}
