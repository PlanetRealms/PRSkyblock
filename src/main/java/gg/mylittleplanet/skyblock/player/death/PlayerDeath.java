package gg.mylittleplanet.skyblock.player.death;

import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.jetbrains.annotations.NotNull;

public record PlayerDeath(@NotNull LocationData deathLocation, long deathTime) {
}
