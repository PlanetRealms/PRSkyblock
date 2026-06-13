package com.planetrealms.skyblock.player.death;

import com.planetrealms.protocol.location.LocationData;
import org.jetbrains.annotations.NotNull;

public record PlayerDeath(@NotNull LocationData deathLocation, long deathTime) {
}
