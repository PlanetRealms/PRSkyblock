package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.protocol.location.LocationData;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record LeaderboardHologramData(String id, LocationData locationData, String configId) {
}
