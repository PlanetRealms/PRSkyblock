package gg.mylittleplanet.skyblock.trade.requests;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class TradeRequestManager {

    private final Table<UUID, UUID, PlayerTradeInfo> pendingRequests = HashBasedTable.create();

    public void addRequest(@NotNull UUID target, @NotNull PlayerTradeInfo tradeInfo) {
        final Player player = Bukkit.getPlayer(target);
        if (player == null) return;

        player.sendMessage("You received a trade request. Type /trade accept " + tradeInfo.playerName() + " to accept.");
        this.pendingRequests.put(player.getUniqueId(), tradeInfo.playerId(), tradeInfo);
    }

    public @Nullable PlayerTradeInfo getRequest(@NotNull Player player, @NotNull UUID uuid) {
        return this.pendingRequests.get(player.getUniqueId(), uuid);
    }
}
