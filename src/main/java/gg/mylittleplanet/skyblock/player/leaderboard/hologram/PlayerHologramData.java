package gg.mylittleplanet.skyblock.player.leaderboard.hologram;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public record PlayerHologramData(@NotNull Location location,
                                 @NotNull MLPEconomyType economyType) {
}
