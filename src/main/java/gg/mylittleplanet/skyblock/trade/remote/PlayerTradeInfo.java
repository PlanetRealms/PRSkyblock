package gg.mylittleplanet.skyblock.trade.remote;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlayerTradeInfo(@NotNull UUID playerId,
                              @NotNull String playerName,
                              @NotNull String playerServer) {

    public static @NotNull PlayerTradeInfo of(@NotNull Player player) {
        return new PlayerTradeInfo(player.getUniqueId(), player.getName(), MLPSkyblock.INSTANCE.getServerId());
    }
}